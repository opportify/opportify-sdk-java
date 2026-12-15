## Requirements

Building the API client library requires:
1. Java 1.8+
2. Maven (3.8.3+)/Gradle (7.2+)

## Installation

To install the API client library to your local Maven repository, run:

```shell
mvn clean install
```

### Maven users

Add this dependency to your project's POM:

```xml
<dependency>
  <groupId>ai.opportify</groupId>
  <artifactId>opportify-sdk-java</artifactId>
  <version>0.7.0</version>
  <scope>compile</scope>
</dependency>
```

### Gradle users

Add this dependency to your project's build file:

```groovy
  repositories {
    mavenCentral()     // Needed if the 'opportify-sdk-java' jar has been published to maven central.
    mavenLocal()       // Needed if the 'opportify-sdk-java' jar has been published to the local maven repo.
  }

  dependencies {
     implementation "ai.opportify:opportify-sdk-java:0.7.0"
  }
```

### Local development

At first generate the JAR by executing:

```shell
mvn clean package
```

Then manually install the following JARs:

* `target/opportify-sdk-java-0.7.0.jar`
* `target/lib/*.jar`

## Getting Started

Please follow the [installation](#installation) instruction and execute the following Java code:

```java

// Import classes:
import ai.opportify.client.ApiClient;
import ai.opportify.client.ApiException;
import ai.opportify.client.Configuration;
import ai.opportify.client.auth.*;
import ai.opportify.client.model.*;
import ai.opportify.client.api.EmailInsightsApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.opportify.ai/insights/v1");
    
    // Configure API key authorization: opportifyToken
    ApiKeyAuth opportifyToken = (ApiKeyAuth) defaultClient.getAuthentication("opportifyToken");
    opportifyToken.setApiKey("YOUR API KEY");
    // Uncomment the following line to set a prefix for the API key, e.g. "Token" (defaults to null)
    //opportifyToken.setApiKeyPrefix("Token");

    EmailInsightsApi apiInstance = new EmailInsightsApi(defaultClient);
    AnalyzeEmailRequest analyzeEmailRequest = new AnalyzeEmailRequest(); // AnalyzeEmailRequest | 
    try {
      AnalyzeEmail200Response result = apiInstance.analyzeEmail(analyzeEmailRequest);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling EmailInsightsApi#analyzeEmail");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}

```

## Documentation for API Endpoints

All URIs are relative to *https://api.opportify.ai/insights/v1*

Class | Method | HTTP request | Description
------------ | ------------- | ------------- | -------------
*EmailInsightsApi* | [**analyzeEmail**](docs/EmailInsightsApi.md#analyzeEmail) | **POST** /email/analyze | Analyze Email
*IpInsightsApi* | [**analyzeIp**](docs/IpInsightsApi.md#analyzeIp) | **POST** /ip/analyze | Analyze IP


## Documentation for Models

 - [AbuseContact](docs/AbuseContact.md)
 - [AdminContact](docs/AdminContact.md)
 - [AnalyzeEmail200Response](docs/AnalyzeEmail200Response.md)
 - [AnalyzeEmail400Response](docs/AnalyzeEmail400Response.md)
 - [AnalyzeEmail400ResponseError](docs/AnalyzeEmail400ResponseError.md)
 - [AnalyzeEmail500Response](docs/AnalyzeEmail500Response.md)
 - [AnalyzeEmail500ResponseError](docs/AnalyzeEmail500ResponseError.md)
 - [AnalyzeEmailRequest](docs/AnalyzeEmailRequest.md)
 - [AnalyzeIp200Response](docs/AnalyzeIp200Response.md)
 - [AnalyzeIp400Response](docs/AnalyzeIp400Response.md)
 - [AnalyzeIp400ResponseError](docs/AnalyzeIp400ResponseError.md)
 - [AnalyzeIp404Response](docs/AnalyzeIp404Response.md)
 - [AnalyzeIp500Response](docs/AnalyzeIp500Response.md)
 - [AnalyzeIpRequest](docs/AnalyzeIpRequest.md)
 - [Asn](docs/Asn.md)
 - [BlockListed](docs/BlockListed.md)
 - [EmailDNS](docs/EmailDNS.md)
 - [Geo](docs/Geo.md)
 - [INTERNALERROR](docs/INTERNALERROR.md)
 - [INVALIDEMAIL](docs/INVALIDEMAIL.md)
 - [IPVALIDATIONFAILED](docs/IPVALIDATIONFAILED.md)
 - [MALFORMEDREQUEST](docs/MALFORMEDREQUEST.md)
 - [NOTFOUND](docs/NOTFOUND.md)
 - [Organization](docs/Organization.md)
 - [RiskReport](docs/RiskReport.md)
 - [TechContact](docs/TechContact.md)
 - [TrustedProvider](docs/TrustedProvider.md)
 - [Whois](docs/Whois.md)


<a id="documentation-for-authorization"></a>
## Documentation for Authorization


Authentication schemes defined for the API:
<a id="opportifyToken"></a>
### opportifyToken

- **Type**: API key
- **API key parameter name**: x-opportify-token
- **Location**: HTTP header


## Recommendation

It's recommended to create an instance of `ApiClient` per thread in a multithreaded environment to avoid any potential issues.

## Author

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
