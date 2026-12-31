#!/bin/bash
# Usage: record.sh build|boot|take. Builds the app, starts a simulator, then runs the walkthrough
# and records the screen to /tmp/demo/demo.mov. Every slow step has a time limit.
set -m # So the recorder gets the interrupt that ends the video.
out=/tmp/demo
mkdir -p $out
app=dev.russellcullen.moxcounter.ios
limit() { perl -e 'alarm shift; exec @ARGV' "$@"; }
say() { echo "$(date -u +%T) $*" | tee -a /tmp/stages.txt; cp /tmp/stages.txt $out/; }
udid=$(cat /tmp/udid 2>/dev/null)
# First-boot work slows a simulator down for minutes. Waits until screenshots are quick again.
settle() {
  quick=0
  for _ in $(seq 40); do
    start=$SECONDS
    limit 30 xcrun simctl io "$udid" screenshot $out/settle.png > /dev/null 2>&1; code=$?
    took=$((SECONDS - start))
    say "screenshot exit $code in ${took}s, $(uptime | sed 's/.*load/load/'), $(memory_pressure | tail -1)"
    ps -Aro %cpu,%mem,comm | head -8 >> $out/top.txt; echo >> $out/top.txt
    if [ $code = 0 ] && [ $took -le 3 ]; then quick=$((quick + 1)); else quick=0; fi
    [ $quick -ge 3 ] && return
    sleep 15
  done
}
flags="-project iosApp/iosApp.xcodeproj -scheme Demo -configuration Release -derivedDataPath /tmp/derived"
signing="ARCHS=arm64 CODE_SIGN_STYLE=Manual CODE_SIGN_IDENTITY=- CODE_SIGNING_REQUIRED=NO DEVELOPMENT_TEAM= PROVISIONING_PROFILE_SPECIFIER="

case $1 in
build)
  say build
  limit 1500 xcodebuild build-for-testing $flags -destination 'generic/platform=iOS Simulator' $signing > $out/build.log 2>&1
  code=$?
  say "build exit $code"
  ./gradlew --stop > /dev/null # Frees memory for the simulator.
  exit $code
  ;;
boot)
  say boot
  xcrun simctl list devices available > $out/devices.txt
  udid=$(xcrun simctl list devices available -j | python3 -c "
import json, sys
devices = json.load(sys.stdin)['devices']
print(next(d['udid'] for r in sorted(devices, reverse=True) if '.$RUNTIME' in r for d in devices[r] if d['name'] == '$DEVICE'))")
  echo "$udid" > /tmp/udid
  limit 600 xcrun simctl bootstatus "$udid" -b > $out/boot.log 2>&1
  say "boot exit $?"
  settle
  # Load the policy once, so Safari's first-run screens and a cold start stay out of the way.
  limit 180 xcrun simctl openurl "$udid" "https://github.com/russellcullen/MoxCounter/blob/main/PRIVACY.md"
  say "openurl exit $?"
  sleep 25
  limit 60 xcrun simctl io "$udid" screenshot $out/safari.png
  say "screenshot exit $?"
  ;;
take)
  rm -f $out/{ready,go,done,demo.mov,test.log,miss-*,tree-*}
  # A fresh install, so the walkthrough starts like a first launch.
  limit 60 xcrun simctl uninstall "$udid" $app
  limit 120 xcrun simctl install "$udid" /tmp/derived/Build/Products/Release-iphonesimulator/iosApp.app
  say "install exit $?"
  # The first launch after an install takes many seconds on a slow machine. Get it out of the way.
  limit 120 xcrun simctl launch "$udid" $app
  sleep 30
  limit 60 xcrun simctl terminate "$udid" $app
  settle
  say "test starts"
  limit 900 xcodebuild test-without-building $flags -destination "id=$udid" -parallel-testing-enabled NO > $out/test.log 2>&1 &
  test=$!
  for _ in $(seq 420); do [ -e $out/ready ] && break; kill -0 $test 2>/dev/null || break; sleep 1; done
  [ -e $out/ready ] || { say "test never got ready"; limit 30 xcrun simctl io "$udid" screenshot $out/stuck.png; kill $test; exit 1; }
  xcrun simctl io "$udid" recordVideo --codec=h264 --force $out/demo.mov 2> $out/recorder.log &
  recorder=$!
  for _ in $(seq 60); do grep -q 'Recording started' $out/recorder.log && break; sleep 0.5; done
  touch $out/go
  say recording
  for _ in $(seq 300); do [ -e $out/done ] && break; kill -0 $test 2>/dev/null || break; sleep 1; done
  kill -INT $recorder
  for _ in $(seq 60); do kill -0 $recorder 2>/dev/null || break; sleep 1; done
  kill -9 $recorder 2>/dev/null
  wait $test
  say "test exit $?"
  ;;
esac
