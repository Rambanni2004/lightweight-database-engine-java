#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
javac -d out src/main/java/com/database/*.java
java -cp out com.database.Main
