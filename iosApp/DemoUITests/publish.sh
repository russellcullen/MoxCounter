#!/bin/bash
# Hands the logs and video over on this branch.
git checkout -q -- .
rm -rf demo && mkdir demo && cp /tmp/demo/* demo/
[ -e demo/build.log ] && tail -c 200000 /tmp/demo/build.log > demo/build.log
git add demo && git commit -qm "Temporary recording: $1" && git pull -q --rebase && git push -q
true
