#!/usr/bin/env bash
set -euo pipefail

# Usage: ./install-maven.sh [version]
MAVEN_VERSION=${1:-3.9.6}
ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
INSTALL_DIR="$ROOT_DIR/.maven/apache-maven-$MAVEN_VERSION"

if [ -d "$INSTALL_DIR" ]; then
  echo "Maven $MAVEN_VERSION already installed at $INSTALL_DIR"
  exit 0
fi

mkdir -p "$ROOT_DIR/.maven"
URL="https://downloads.apache.org/maven/maven-3/$MAVEN_VERSION/binaries/apache-maven-$MAVEN_VERSION-bin.tar.gz"
echo "Downloading Maven $MAVEN_VERSION from $URL"
dest="$ROOT_DIR/.maven/apache-maven-$MAVEN_VERSION-bin.tar.gz"
curl -fsSL "$URL" -o "$dest"
tar -xzf "$dest" -C "$ROOT_DIR/.maven"
rm -f "$dest"

echo "Maven installed to $INSTALL_DIR"
echo "Run '$ROOT_DIR/mvnw-local' to use the local Maven." 
