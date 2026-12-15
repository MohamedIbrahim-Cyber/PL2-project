#!/bin/sh
# Build and run the PL2 store (Linux / macOS).
#
#   ./run.sh           build and open the login window
#   ./run.sh --demo    build and run the old console demo instead
#
# Needs a JDK on the PATH: check with "javac -version".
set -e
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
    echo "javac was not found. Install a JDK (17 or newer) and try again."
    exit 1
fi

rm -rf build
mkdir -p build
javac -encoding UTF-8 -d build src/project/*.java
exec java -cp build src.project.Main "$@"
