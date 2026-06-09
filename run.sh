#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mvn -q clean package
java --enable-native-access=ALL-UNNAMED -jar target/nba-season-database-1.0.0.jar
