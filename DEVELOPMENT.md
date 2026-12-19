# Developing the Opportify SDK for Java

## Layout

| Path | What it is | Maintained |
|---|---|---|
| `src/main/java/ai/opportify/sdk/` | `FraudProtection`, `EmailInsights`, `IpInsights`, `OpportifyException`: the simple entry points | by hand |
| `src/main/java/ai/opportify/client/` (except `fraud/`) | Insights API client, API classes and models, generated from `openapi-insights.yml` | generated, never edit by hand |
| `src/main/java/ai/opportify/client/fraud/` | Fraud Protection API client, API class and models, generated from `openapi-fraud-intel.yml` | generated, never edit by hand |
| `src/test/` | Tests for the wrapper and for the TLS hardening in both `ApiClient`s | by hand |
| `openapi-generator-config.yaml`, `openapi-generator-fraud-config.yaml` | Generator settings for each API: packages, Maven coordinates, metadata, type mappings | by hand |
| `.openapi-generator-ignore` | Files the generator must not create or overwrite | by hand |
| `scripts/generate.sh` | Regenerates the client and re-applies the local patches | by hand |
| `scripts/patches/` | Changes to generated code that must survive regeneration | by hand |
| `pom.xml`, `README.md` | Build, release profile, user documentation | by hand |

## Requirements

- JDK 17 or 21 to build (the library itself targets Java 8)
- Maven 3.9.11 or a later 3.9.x (maven-source-plugin 3.4.0 is built against 3.9.11). The release build pins 3.9.16 (see `.github/scripts/install-maven.sh`); avoid Maven 3.10.0, which breaks the Central bundle.
- [OpenAPI Generator](https://openapi-generator.tech) CLI **7.28.0**, only to regenerate (`brew install openapi-generator`)

## Build and test

```shell
mvn -B verify
```

This compiles, runs the tests and builds the jar, sources jar and javadoc jar. The tests use OkHttp's `MockWebServer`, so they need no API key or network access.

To try a local build in another project, install it to your local Maven repository:

```shell
mvn -B install -DskipTests
```

and depend on `ai.opportify:opportify-sdk-java` with the version from `pom.xml`.

## Regenerating the clients

The SDK wraps two generated clients, one per OpenAPI specification:

| Specification | Server | Generated into |
|---|---|---|
| `openapi-insights.yml` (Email Insights, IP Insights) | `https://api.opportify.ai/insights/v1` | `ai.opportify.client` |
| `openapi-fraud-intel.yml` (Fraud Protection) | `https://api.opportify.ai/intel/v1` | `ai.opportify.client.fraud` |

The Fraud Protection client has its own packages and `ApiClient`, so models that both specifications define (such as `Geo` or `RiskReportEmail`) cannot clash. To regenerate both:

```shell
scripts/generate.sh path/to/openapi-insights.yml path/to/openapi-fraud-intel.yml
```

The script:

1. checks that the installed OpenAPI Generator is the pinned version (7.28.0);
2. deletes `src/main/java/ai/opportify/client`, so models removed from a specification do not linger;
3. generates the Insights client in place with `openapi-generator-config.yaml`;
4. generates the Fraud Protection client in a temporary folder with `openapi-generator-fraud-config.yaml` and copies only its sources into the project;
5. removes imports of models the generator referenced but did not create (multipart-only request schemas);
6. applies every patch in `scripts/patches/`.

The two config files differ only in their packages. They set the Maven coordinates, project metadata and User-Agent, map `date-time` fields to `String`, keep unknown response fields instead of failing (`disallowAdditionalPropertiesIfNotPresent: false`), and leave unset list and map fields `null` so they are not sent (`containerDefaultToNull: true`). No find-and-replace is needed afterwards. The step-by-step equivalent for the Insights client is:

```shell
openapi-generator generate -c openapi-generator-config.yaml -i openapi-insights.yml -o .
```

and for the Fraud Protection client (then copy its `src/main/java/ai/opportify/client/fraud` into the project):

```shell
openapi-generator generate -c openapi-generator-fraud-config.yaml -i openapi-fraud-intel.yml -o /tmp/fraud-intel
```

`.openapi-generator-ignore` keeps the generator away from `pom.xml`, `README.md`, `.gitignore`, `.github/`, `src/test/`, and stops it from adding Markdown docs (`docs/`), Gradle, sbt, Android, Travis and `git_push.sh` files that this project does not use. The reference documentation is the Javadoc, published with every release and browsable on javadoc.io.

After regenerating:

1. Review the diff. Look for added, removed or changed models and endpoints.
2. If an API gained endpoints, add matching methods to `FraudProtection`, `EmailInsights` or `IpInsights`, with tests.
3. If endpoints changed, update the table in the README's *API Reference*.
4. Bump the version (see below) and run `mvn -B verify`.

### Local patches

`scripts/patches/0001-apiclient-always-verify-tls.patch` (Insights) and `0002-fraud-apiclient-always-verify-tls.patch` (Fraud Protection) remove the generated trust-all TLS code: `ApiClient.setVerifyingSsl(false)` throws, and certificate and hostname verification is always on. `ApiClientTlsTest` and `FraudApiClientTlsTest` fail if a regeneration brings the old behaviour back.

If a patch no longer applies after a generator upgrade, `git apply` stops the script. Re-apply the change by hand to the newly generated file, then refresh the patch:

```shell
# with the freshly generated, unpatched file saved as /tmp/ApiClient.orig.java
diff -u --label a/src/main/java/ai/opportify/client/ApiClient.java \
        --label b/src/main/java/ai/opportify/client/ApiClient.java \
        /tmp/ApiClient.orig.java src/main/java/ai/opportify/client/ApiClient.java
```

### Upgrading OpenAPI Generator

Change `GENERATOR_VERSION` in `scripts/generate.sh`, regenerate, and compare the generated `pom.xml` (write it to a scratch folder with `openapi-generator generate -c openapi-generator-config.yaml -i openapi-insights.yml -o /tmp/gen`) with ours: bring over new dependency versions by hand, since `pom.xml` is not regenerated.

## Versioning

The version lives in `pom.xml` (`<version>`), both `openapi-generator-*config.yaml` files (`artifactVersion` and `httpUserAgent`) and the install snippets in `README.md`. The generated `ApiClient` and `Configuration` classes take it from the config files. Keep them all in step. Follow [semantic versioning](https://semver.org): a major bump for breaking changes (and add an *Upgrading to X* note to the README), a minor bump for new endpoints or models, a patch bump otherwise.

## Releasing

Releases are fully automated, the same way as the Node.js and PHP SDKs:

1. Merge pull requests into `main`. [Release Drafter](.github/workflows/main.yml) keeps a draft release up to date and picks the next version from the PR labels (`major`; `minor`/`feature`/`enhancement`; anything else is a patch).
2. Publish the draft release on GitHub.
3. [`publish.yml`](.github/workflows/publish.yml) does the rest:
   - takes the version from the tag (`v1.2.3` → `1.2.3`) and sets it in the POM for the build;
   - stops if the tag is not `vX.Y.Z[-suffix]` or if that version is already on Maven Central;
   - if the tag is lower than the version in `pom.xml` (Release Drafter only counts published releases, so this happens on the first release or after a regeneration PR bumped `pom.xml`), publishes the `pom.xml` version instead and moves the release to that tag;
   - tests, signs (GPG) and uploads to Maven Central through the Sonatype Central Portal (`mvn -Prelease deploy`), and waits until the version is live;
   - attaches the jar, sources, javadoc, POM and signatures to the GitHub release.

Maven Central versions are immutable: a published version can never be replaced or deleted. Ship a fix as a new version.

If the workflow fails before the upload, fix the cause and re-run the failed job. If it fails after Central accepted the upload, do not re-run: check the deployment at https://central.sonatype.com/publishing/deployments.

Pull requests that change `pom.xml` or `publish.yml` run a dry run that builds the Central bundle without signing or uploading.

### One-off setup

The workflow reads these secrets. Store them as secrets of the `maven-central` environment (Settings → Environments), not as repository or organization secrets: then only the publish job, which runs for release tags and has a read-only token, can read them.

| Secret | What it is |
|---|---|
| `MAVEN_CENTRAL_USERNAME` | Central Portal user token, username part (central.sonatype.com → View Account → Generate User Token) |
| `MAVEN_CENTRAL_PASSWORD` | Central Portal user token, password part |
| `MAVEN_GPG_PRIVATE_KEY` | ASCII-armoured private key used to sign releases (`gpg --armor --export-secret-keys <KEY_ID>`) |
| `MAVEN_GPG_PASSPHRASE` | Passphrase of that key |

The `ai.opportify` namespace must be verified in the Central Portal (DNS TXT record on `opportify.ai`), and the public half of the signing key must be on a public key server (for example `gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>`).
