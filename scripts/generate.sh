#!/usr/bin/env bash
# Regenerates the OpenAPI client (src/main/java/ai/opportify/client) and docs/ from the
# Opportify Insights OpenAPI spec, then re-applies the local patches in scripts/patches.
#
# Usage: scripts/generate.sh <path-or-url-to-openapi-insights.yml>
#
# Requires openapi-generator (CLI) at the version below, and git.
set -euo pipefail

GENERATOR_VERSION="7.28.0"

if [ "$#" -ne 1 ]; then
  echo "Usage: $0 <path-or-url-to-openapi-insights.yml>" >&2
  exit 64
fi
SPEC="$1"

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

if ! command -v openapi-generator >/dev/null 2>&1; then
  echo "openapi-generator not found. Install it (for example: brew install openapi-generator)." >&2
  exit 1
fi
INSTALLED="$(openapi-generator version | tail -n 1 | tr -d '[:space:]')"
if [ "$INSTALLED" != "$GENERATOR_VERSION" ]; then
  echo "openapi-generator $GENERATOR_VERSION is required, found $INSTALLED." >&2
  echo "Update GENERATOR_VERSION here only together with a full regeneration." >&2
  exit 1
fi

# Remove generated output first so models dropped from the spec do not linger.
# The hand-written wrapper lives in ai/opportify/sdk and is not touched.
rm -rf src/main/java/ai/opportify/client docs

openapi-generator generate \
  --config openapi-generator-config.yaml \
  --input-spec "$SPEC" \
  --output .

# openapi-generator 7.28.0 imports models for multipart-only request schemas
# (for example BatchAnalyzeEmailsRequest1) without generating them, because form
# models are skipped. Drop imports of models that do not exist so the code compiles.
MODEL_DIR=src/main/java/ai/opportify/client/model
for api in src/main/java/ai/opportify/client/api/*.java; do
  grep -o '^import ai\.opportify\.client\.model\.[A-Za-z0-9_]*;' "$api" \
    | sed -e 's/^import ai\.opportify\.client\.model\.//' -e 's/;$//' \
    | while read -r model; do
        if [ ! -f "$MODEL_DIR/$model.java" ]; then
          echo "Removing import of missing model $model from $api"
          sed -i.bak "/^import ai\.opportify\.client\.model\.$model;\$/d" "$api"
          rm -f "$api.bak"
        fi
      done
done

for patch in scripts/patches/*.patch; do
  [ -e "$patch" ] || continue
  echo "Applying $patch"
  git apply --whitespace=nowarn "$patch"
done

echo "Done. Review the diff, then run: mvn -B verify"
