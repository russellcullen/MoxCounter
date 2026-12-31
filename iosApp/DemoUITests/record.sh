#!/bin/bash
# Runs the walkthrough on the simulator in $UDID and records its screen to /tmp/demo/demo.mov.
set -m # So the recorder gets the interrupt that ends the video.
rm -rf /tmp/demo && mkdir -p /tmp/demo
xcodebuild build-for-testing $XCARGS > /tmp/demo/build.log 2>&1 || { tail -60 /tmp/demo/build.log; exit 1; }
# Load the policy once, so Safari's first-run screens and a cold start stay out of the way.
xcrun simctl openurl "$UDID" "https://github.com/russellcullen/MoxCounter/blob/main/PRIVACY.md"
sleep 30
xcrun simctl io "$UDID" screenshot /tmp/demo/safari.png
# A fresh install, so the walkthrough starts like a first launch.
xcrun simctl uninstall "$UDID" dev.russellcullen.moxcounter.ios
xcodebuild test-without-building $XCARGS > /tmp/demo/test.log 2>&1 &
test=$!
for _ in $(seq 300); do [ -e /tmp/demo/ready ] && break; sleep 1; done
xcrun simctl io "$UDID" recordVideo --codec=h264 --force /tmp/demo/demo.mov 2> /tmp/demo/recorder.log &
recorder=$!
for _ in $(seq 60); do grep -q 'Recording started' /tmp/demo/recorder.log && break; sleep 0.5; done
touch /tmp/demo/go
for _ in $(seq 360); do [ -e /tmp/demo/done ] && break; kill -0 $test 2>/dev/null || break; sleep 1; done
kill -INT $recorder
wait $recorder
wait $test
echo "test exit $?" >> /tmp/demo/test.log
# Needs the privacy policy link from main.
