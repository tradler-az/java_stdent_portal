#!/bin/zsh
# Run script for SRMS project
cd srm_chuka
java -cp "lib/mysql-connector-j.jar:classes:src:." com.chuka.srms.view.MainFrame
echo "Application started."
