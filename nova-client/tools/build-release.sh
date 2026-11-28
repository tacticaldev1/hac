#!/usr/bin/env bash
set -euo pipefail
if ! command -v java >/dev/null 2>&1; then
  echo "Java 21 is required (java not found)." >&2
  exit 1
fi
JAVA_VERSION="$(java -version 2>&1 | head -n 1)"
echo "Using $JAVA_VERSION"
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle 8.12.1 is required and must be on PATH." >&2
  exit 1
fi
gradle --no-daemon clean build
echo "Build complete. Candidate JARs:"
find build/libs -maxdepth 1 -type f -name '*.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' -print
