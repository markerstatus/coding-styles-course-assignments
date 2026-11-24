#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"

javac Exercise8Iterators.java 
javac Exercise8Streams.java
echo "Build complete, lets run it"
