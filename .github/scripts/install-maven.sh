#!/usr/bin/env bash
# Installs the Maven version in $MAVEN_VERSION from archive.apache.org, checks its
# SHA-512, and puts it first on PATH for the rest of the job.
# Why not the runner's Maven: 3.10.0 makes central-publishing-maven-plugin add
# local-repository files to the bundle, which Central rejects (apache/maven#13388).
set -euo pipefail
: "${MAVEN_VERSION:?MAVEN_VERSION must be set}"
base="https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz"
curl -fsSL "$base" -o "$RUNNER_TEMP/maven.tgz"
echo "$(curl -fsSL "$base.sha512" | cut -d' ' -f1)  $RUNNER_TEMP/maven.tgz" | sha512sum -c -
tar -xzf "$RUNNER_TEMP/maven.tgz" -C "$RUNNER_TEMP"
echo "$RUNNER_TEMP/apache-maven-${MAVEN_VERSION}/bin" >> "$GITHUB_PATH"
