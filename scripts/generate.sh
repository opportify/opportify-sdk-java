#!/usr/bin/env bash
# Regenerates the OpenAPI clients and their reference docs, then re-applies the local
# patches in scripts/patches:
#   - Insights API (openapi-insights.yml)          -> src/main/java/ai/opportify/client, docs/
#   - Fraud Protection API (openapi-fraud-intel.yml) -> src/main/java/ai/opportify/client/fraud, docs/fraud/
#
# Usage: scripts/generate.sh <openapi-insights.yml> <openapi-fraud-intel.yml>
#        (paths or URLs)
#
# Requires openapi-generator (CLI) at the version below, and git.
set -euo pipefail

GENERATOR_VERSION="7.28.0"

if [ "$#" -ne 2 ]; then
  echo "Usage: $0 <openapi-insights.yml> <openapi-fraud-intel.yml>" >&2
  exit 64
fi
INSIGHTS_SPEC="$1"
FRAUD_SPEC="$2"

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

# Remove generated output first so models dropped from a spec do not linger.
# The hand-written wrapper lives in ai/opportify/sdk and is not touched.
rm -rf src/main/java/ai/opportify/client docs

# Insights API, generated in place. .openapi-generator-ignore keeps the generator
# away from the files we maintain by hand.
openapi-generator generate \
  --config openapi-generator-config.yaml \
  --input-spec "$INSIGHTS_SPEC" \
  --output .

# Fraud Protection API, generated in a scratch folder: only its sources and docs are
# kept, because its project files (pom.xml, README.md, ...) would clash with ours.
FRAUD_OUT="$(mktemp -d)"
trap 'rm -rf "$FRAUD_OUT"' EXIT
openapi-generator generate \
  --config openapi-generator-fraud-config.yaml \
  --input-spec "$FRAUD_SPEC" \
  --output "$FRAUD_OUT"
cp -R "$FRAUD_OUT/src/main/java/ai/opportify/client/fraud" src/main/java/ai/opportify/client/fraud
mkdir -p docs/fraud
cp "$FRAUD_OUT"/docs/*.md docs/fraud/

# openapi-generator 7.28.0 imports models for multipart-only request schemas
# (for example BatchAnalyzeEmailsRequest1) without generating them, because form
# models are skipped. Drop imports of models that do not exist so the code compiles.
for package_dir in src/main/java/ai/opportify/client src/main/java/ai/opportify/client/fraud; do
  package="$(echo "${package_dir#src/main/java/}" | tr '/' '.')"
  package_re="$(echo "$package" | sed 's/\./\\./g')"
  for api in "$package_dir"/api/*.java; do
    grep -o "^import $package_re\\.model\\.[A-Za-z0-9_]*;" "$api" \
      | sed -e "s/^import $package_re\\.model\\.//" -e 's/;$//' \
      | while read -r model; do
          if [ ! -f "$package_dir/model/$model.java" ]; then
            echo "Removing import of missing model $model from $api"
            sed -i.bak "/^import $package_re\\.model\\.$model;\$/d" "$api"
            rm -f "$api.bak"
          fi
        done
  done
done

for patch in scripts/patches/*.patch; do
  [ -e "$patch" ] || continue
  echo "Applying $patch"
  git apply --whitespace=nowarn "$patch"
done

echo "Done. Review the diff, then run: mvn -B verify"
