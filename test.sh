#!/bin/sh
set -eu
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out" app/src/main/java/com/accord/earth/Dashboard.java app/src/main/java/com/accord/earth/Vehicle.java checks/DashboardTest.java
java -cp "$out" com.accord.earth.DashboardTest
