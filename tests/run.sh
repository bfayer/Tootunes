#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=app/src/main/java/games/whistle/circle
javac -encoding UTF-8 -d "$out" "$src"/{Score,Carols,Tuning,Whistles}.java tests/*.java
for suite in Test TuneTest ChangesTest PairTest Repeat; do
    java -cp "$out" "games.whistle.circle.$suite"
done
