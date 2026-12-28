#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/.."
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
javac -d "$T" src/main/java/dev/ccnc/home/RichWidgetLayout.java test/RichWidgetLayoutTest.java
java -cp "$T" dev.ccnc.home.RichWidgetLayoutTest
