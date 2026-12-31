#!/bin/bash
# Hands the logs and video over on this branch.
git checkout -q -- .
dir=demo/$RUNTIME
rm -rf $dir && mkdir -p $dir && cp /tmp/demo/* $dir/
[ -e $dir/build.log ] && tail -c 200000 /tmp/demo/build.log > $dir/build.log
git add demo && git commit -qm "Temporary recording, $RUNTIME: $1"
for _ in 1 2 3 4; do git pull -q --rebase && git push -q && break; sleep 5; done
true
