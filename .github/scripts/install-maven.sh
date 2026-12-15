#!/usr/bin/env bash
# Installs the Maven version in $MAVEN_VERSION from archive.apache.org, checks it
# against a SHA-512 pinned here, and puts it first on PATH for the rest of the job.
# Why not the runner's Maven: 3.10.0 makes central-publishing-maven-plugin add
# local-repository files to the bundle, which Central rejects (apache/maven#13388).
# To change version, add its SHA-512 from
# https://downloads.apache.org/maven/maven-3/<version>/binaries/ and Maven Central.
set -euo pipefail
: "${MAVEN_VERSION:?MAVEN_VERSION must be set}"
case "$MAVEN_VERSION" in
  3.9.16) sha512=831a8591fe20c8243b1dbe7d71e3244f31d1665b0804b2e825e38cbbe5ce0cafb8338851f90780735568773e0a6cd07bbec107cda0b896b008b861075358b6f6 ;;
  *) echo "::error::No pinned SHA-512 for Maven $MAVEN_VERSION in $0"; exit 1 ;;
esac
url="https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz"
curl -fsSL "$url" -o "$RUNNER_TEMP/maven.tgz"
echo "$sha512  $RUNNER_TEMP/maven.tgz" | sha512sum -c -
tar -xzf "$RUNNER_TEMP/maven.tgz" -C "$RUNNER_TEMP"
echo "$RUNNER_TEMP/apache-maven-${MAVEN_VERSION}/bin" >> "$GITHUB_PATH"
