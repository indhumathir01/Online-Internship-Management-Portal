#!/usr/bin/env bash
# Starts the Internship Portal on macOS / Linux.
# Requires: JDK 17+, Maven, MySQL running with database/schema.sql loaded.
cd "$(dirname "$0")/../backend" || exit 1
echo "Starting Online Internship Management Portal ..."
mvn compile exec:java
