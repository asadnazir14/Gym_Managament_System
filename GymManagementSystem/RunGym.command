#!/bin/bash
cd "$(dirname "$0")"
mkdir -p out
javac -d out $(find src -name "*.java") || {
    echo "Compilation failed."
    read -p "Press Enter to close..."
    exit 1
}
java -cp out gym.Main
