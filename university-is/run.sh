#!/bin/sh
# ./run.sh — программа, ./run.sh test — проверки
cd "$(dirname "$0")"
javac -encoding UTF-8 -d out src/university/*.java test/university/*.java || exit 1
if [ "$1" = test ]; then java -cp out university.UniversityTest
else java -cp out university.ConsoleApp; fi
