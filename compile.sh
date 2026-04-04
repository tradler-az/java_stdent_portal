#!/bin/zsh
# Compile script for SRMS project
cd srm_chuka
javac -cp "lib/mysql-connector-j.jar:src:classes" $(find src -name "*.java") -d classes
echo "Compilation completed. Class files are in srm_chuka/classes/"
