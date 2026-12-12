#!/usr/bin/bash
PROJECT_NAME="JavaCodingConventions"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DOC_HOME=$(realpath "$SCRIPT_DIR/../src")

cd "$DOC_HOME" || exit 1

grep --line-number --with-filename --binary-file=without-match --directories=recurse --group-separator=------------------- --context=0 --color=always --include=*.tex "$*" *
