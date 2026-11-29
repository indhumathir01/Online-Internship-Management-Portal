@echo off
REM Starts the Internship Portal on Windows.
REM Requires: JDK 17+, Maven, MySQL running with database/schema.sql loaded.
cd /d "%~dp0..\backend"
echo Starting Online Internship Management Portal ...
call mvn compile exec:java
pause
