# Opportify SDK for Java

Official Java SDK for the [Opportify](https://www.opportify.ai?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem) APIs: **Fraud Protection**, **Email Insights** and **IP Insights** for fraud prevention, lead quality and security.

[Sign Up Free](https://www.opportify.ai?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem)

## Table of Contents

- [Products](#products)
- [Requirements](#requirements)
- [Installation](#installation)
- [Getting Started](#getting-started)
  - [Calling Fraud Protection](#calling-fraud-protection)
  - [Calling Email Insights](#calling-email-insights)
  - [Calling IP Insights](#calling-ip-insights)
- [Batch Analysis](#batch-analysis)
- [Batch Exports](#batch-exports)
- [Handling Errors](#handling-errors)
- [Configuration](#configuration)
- [Using the Generated Client Directly](#using-the-generated-client-directly)
- [Upgrading](#upgrading)
- [API Reference](#api-reference)
- [Development](#development)

## Products

This SDK gives you access to three Opportify products with one API key.

**Fraud Protection** gives one advisory risk score per submission, using email, IP, content, velocity and geographic signals together. Add the optional Opportify JS script (**Full Signal**) and behavioral signals join the same score. **Email Insights** and **IP Insights** are also available on their own when you only need one signal.

| | Fraud Protection | Email Insights (standalone) | IP Insights (standalone) |
|---|:---:|:---:|:---:|
| One risk score per submission | ✅ | Email only | IP only |
| Email analysis: deliverability, disposable and role addresses, SPF, DKIM and DMARC, domain | ✅ | ✅ | — |
| IP analysis: VPN, proxy and Tor, geolocation, WHOIS, blocklists | ✅ | — | ✅ |
| Content analysis, such as gibberish names | ✅ | — | — |
| Velocity and geographic consistency checks | ✅ | — | — |
| Behavioral signals with the optional JS script (Full Signal) | ✅ | — | — |
| Batch analysis and exports | — | ✅ | ✅ |

Fraud Protection returns the same email and IP analysis fields as Email Insights and IP Insights, alongside its overall score. Scores are advisory: you decide what to do with them. See [Fraud Protection](https://www.opportify.ai/products/fraud-protection?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem), [Email Insights](https://www.opportify.ai/products/email-insights?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem), [IP Insights](https://www.opportify.ai/products/ip-insights?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem) and [pricing](https://www.opportify.ai/pricing?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem).

Requests are authenticated with your API key in the `x-opportify-token` header. Fraud Protection is served from `https://api.opportify.ai/intel/v1`, Email Insights and IP Insights from `https://api.opportify.ai/insights/v1`.

## Requirements

Java 8 or later.

## Installation

The SDK is published on [Maven Central](https://central.sonatype.com/artifact/ai.opportify/opportify-sdk-java) as `ai.opportify:opportify-sdk-java`. Every [GitHub release](https://github.com/opportify/opportify-sdk-java/releases) has the same version there, and the release also carries the signed jars.

### Maven

```xml
<dependency>
  <groupId>ai.opportify</groupId>
  <artifactId>opportify-sdk-java</artifactId>
  <version>0.8.0</version>
</dependency>
```

### Gradle

```groovy
repositories {
    mavenCentral()
}

dependencies {
    implementation "ai.opportify:opportify-sdk-java:0.8.0"
}
```

## Getting Started

The `ai.opportify.sdk` package has one class per product: `FraudProtection`, `EmailInsights` and `IpInsights`. Each takes your API key and returns typed response models: `ai.opportify.client.fraud.model` for Fraud Protection, `ai.opportify.client.model` for Email Insights and IP Insights.

### Calling Fraud Protection

Analyze a form submission for fraud risk. The response gives an overall risk score with a breakdown by signal source (email, IP, content, geo, session, velocity).

```java
import ai.opportify.client.fraud.model.AnalyzeFraud200Response;
import ai.opportify.client.fraud.model.AnalyzeFraudRequest;
import ai.opportify.sdk.FraudProtection;
import java.util.Collections;

FraudProtection fraudProtection = new FraudProtection("YOUR-API-KEY");

AnalyzeFraud200Response result = fraudProtection.analyze(new AnalyzeFraudRequest()
        // Identity (at least one of email or userIp is required)
        .email("user@example.com")
        .userIp("203.0.113.10")
        .firstName("Jane")
        .lastName("Doe")
        .username("jane_doe")
        .companyName("Acme Corp")
        .website("https://acme.example.com")

        // Submission context
        .subject("Contact form submission")
        .message("Hello, I am interested in your service.")
        .submissionType("contact")             // for example contact, registration, checkout
        .origin("www.example.com")             // hostname only: no protocol, path or port

        // Address (all optional)
        .city("Springfield")
        .region("IL")
        .country("US")
        .postalCode("62701")

        // Opportify JS script token and form tracking (optional; origin is required with a token)
        .opportifyToken("opportify-generated-token")
        .opportifyFormUUID("uuid-of-the-form")

        // Other form fields as string key-value pairs (optional)
        .formData(Collections.singletonMap("custom_field", "value")));

System.out.println(result.getScore());   // 200-1000, higher is riskier
System.out.println(result.getLevel());   // lowest, low, medium, high or highest
System.out.println(result.getFactors()); // detected risk signals
System.out.println(result.getSources()); // breakdown by source (email, ip, content, geo, session, velocity)
```

`fraudProtection.analyze("user@example.com", "203.0.113.10")` sends just the email and IP address; either may be `null`.

### Calling Email Insights

```java
import ai.opportify.client.model.AnalyzeEmail200Response;
import ai.opportify.client.model.AnalyzeEmailRequest;
import ai.opportify.sdk.EmailInsights;

EmailInsights emailInsights = new EmailInsights("YOUR-API-KEY");

AnalyzeEmail200Response result = emailInsights.analyze(new AnalyzeEmailRequest()
        .email("someone@gmial.com")      // "gmial" is corrected when auto-correction is on
        .enableAI(true)                   // include the risk report
        .enableAutoCorrection(true)
        .enableDomainEnrichment(true));   // include the domain block

System.out.println(result.getIsDeliverable());
System.out.println(result.getRiskReport().getScore());
```

`emailInsights.analyze("someone@example.com")` sends the email with the API defaults.

### Calling IP Insights

```java
import ai.opportify.client.model.AnalyzeIp200Response;
import ai.opportify.client.model.AnalyzeIpRequest;
import ai.opportify.sdk.IpInsights;

IpInsights ipInsights = new IpInsights("YOUR-API-KEY");

AnalyzeIp200Response result = ipInsights.analyze(new AnalyzeIpRequest()
        .ip("203.0.113.10")
        .enableAI(true));

System.out.println(result.getConnectionType());
System.out.println(result.getGeo().getCountryName());
```

## Batch Analysis

Batch jobs run in the background. Submitting one returns a `jobId`; poll `getBatchStatus` until the job is `COMPLETED`, then use the download URLs it returns. JSON and plain-text bodies can be up to 5 MB; file uploads up to about 3.5 MB.

```java
import ai.opportify.client.model.BatchAnalyzeEmails202Response;
import ai.opportify.client.model.BatchAnalyzeEmailsRequest;
import ai.opportify.client.model.GetEmailBatchStatus200Response;
import java.io.File;
import java.util.Arrays;

// 1. A list of emails (JSON)
BatchAnalyzeEmails202Response job = emailInsights.batchAnalyze(new BatchAnalyzeEmailsRequest()
        .emails(Arrays.asList("first@example.com", "second@example.com"))
        .name("Newsletter signups")
        .enableAI(true)
        .enableAutoCorrection(true));

// 2. Plain text, one email per line
emailInsights.batchAnalyzeText("first@example.com\nsecond@example.com");

// 3. A CSV, TSV or XLSX file (the email column is detected automatically)
emailInsights.batchAnalyzeFile(new File("emails.csv"), "Newsletter signups", true, true);

GetEmailBatchStatus200Response status = emailInsights.getBatchStatus(job.getJobId());
System.out.println(status.getStatus() + " " + status.getProgress() + "%");
```

`IpInsights` has the same methods: `batchAnalyze(BatchAnalyzeIpsRequest)`, `batchAnalyzeText(String)`, `batchAnalyzeFile(File, String name, Boolean enableAI)` and `getBatchStatus(String)`.

## Batch Exports

Once a batch job is complete you can request a custom export, with filters and a choice of columns:

```java
import ai.opportify.client.model.ExportCreatedResponse;
import ai.opportify.client.model.ExportRequest;
import ai.opportify.client.model.ExportStatusResponse;
import java.util.Arrays;
import java.util.Collections;

ExportCreatedResponse export = emailInsights.createBatchExport(jobId, new ExportRequest()
        .exportType("csv")
        .filters(Collections.<String, Object>singletonMap("isDeliverable", "yes"))
        .columns(Arrays.asList("emailAddress", "emailProvider", "riskReport.score")));

ExportStatusResponse exportStatus = emailInsights.getBatchExportStatus(jobId, export.getExportId());
if ("COMPLETED".equals(exportStatus.getStatus())) {
    System.out.println(exportStatus.getDownloadUrl());
}
```

`createBatchExport(jobId)` exports with the default settings. `IpInsights` has the same export methods.

## Handling Errors

Every method of `FraudProtection`, `EmailInsights` and `IpInsights` throws `ai.opportify.sdk.OpportifyException`, an unchecked exception, when a call fails:

```java
import ai.opportify.sdk.OpportifyException;

try {
    emailInsights.analyze("not-an-email");
} catch (OpportifyException e) {
    System.err.println(e.getStatusCode());   // HTTP status, for example 400
    System.err.println(e.getErrorCode());    // API error code, for example INVALID_EMAIL
    System.err.println(e.getErrorMessage()); // human-readable message
}
```

| `getErrorCode()` | Meaning |
|---|---|
| An API code such as `INVALID_EMAIL`, `INVALID_TOKEN`, `QUOTA_EXCEEDED`, `TOO_MANY_REQUESTS` | The API rejected the request. See the error models in the [API reference](#api-reference). |
| `HTTP_<status>` | The response had no `errorCode`. The message is the response body. |
| `REQUEST_ERROR` | No response was received (network error, timeout). `getStatusCode()` is `0` and the cause is attached. |
| `INVALID_RESPONSE` | A response arrived but did not match the API specification. |

Invalid arguments throw `IllegalArgumentException` before any request is sent: a blank API key, job ID or email, a missing file, or a Fraud Protection request with neither `email` nor `userIp`, or with `opportifyToken` but no `origin`.

## Configuration

```java
EmailInsights emailInsights = new EmailInsights("YOUR-API-KEY")
        .setHost("https://api.opportify.ai")  // default
        .setPrefix("insights")                // default
        .setVersion("v1");                    // default
```

`FraudProtection` has the same setters; its default prefix is `intel`.

For anything else, such as timeouts, a proxy, or trusting a private CA, configure the underlying generated client:

```java
import ai.opportify.client.ApiClient;

ApiClient apiClient = emailInsights.getApiClient();
apiClient.setConnectTimeout(10_000);
apiClient.setReadTimeout(30_000);
```

You can also build an `ApiClient` yourself (API key, base path and `OkHttpClient`) and pass it to `new EmailInsights(apiClient)`. Fraud Protection has its own generated client: pass an `ai.opportify.client.fraud.ApiClient` to `new FraudProtection(apiClient)`.

TLS certificate and hostname verification is always on (see [Upgrading to 0.7.0](#upgrading-to-070)).

It is recommended to create one `FraudProtection`, `EmailInsights` or `IpInsights` instance per thread in a multithreaded application, and not to change its settings while requests are in flight.

## Using the Generated Client Directly

The `ai.opportify.sdk` classes are a thin layer over the clients generated from the OpenAPI specifications: `ai.opportify.client` for the Insights API and `ai.opportify.client.fraud` for the Fraud Protection API. You can use it directly, for example for asynchronous calls (`analyzeEmailAsync`) or to read response headers (`analyzeEmailWithHttpInfo`):

```java
import ai.opportify.client.ApiClient;
import ai.opportify.client.ApiException;
import ai.opportify.client.api.EmailInsightsApi;
import ai.opportify.client.auth.ApiKeyAuth;
import ai.opportify.client.model.AnalyzeEmail200Response;
import ai.opportify.client.model.AnalyzeEmailRequest;

ApiClient apiClient = new ApiClient();
((ApiKeyAuth) apiClient.getAuthentication("opportifyToken")).setApiKey("YOUR-API-KEY");

EmailInsightsApi api = new EmailInsightsApi(apiClient);
try {
    AnalyzeEmail200Response result = api.analyzeEmail(new AnalyzeEmailRequest().email("someone@example.com"));
} catch (ApiException e) {
    System.err.println(e.getCode() + " " + e.getResponseBody());
}
```

## Upgrading

### Upgrading to 0.8.0

- **New: Fraud Protection.** `ai.opportify.sdk.FraudProtection` and a generated client in `ai.opportify.client.fraud` for `POST /fraud/analyze`.
- **New:** `ai.opportify.sdk.EmailInsights`, `ai.opportify.sdk.IpInsights` and `OpportifyException`, a simpler way to call the Insights API (see [Getting Started](#getting-started)). The generated client in `ai.opportify.client` still works as before.
- **Removed models:** `BatchAnalyzeEmails401Response`, `BatchAnalyzeEmails402Response`, `BatchAnalyzeEmails403Response`, `BatchAnalyzeEmails413Response`, `BatchAnalyzeEmails429Response` and `BatchAnalyzeIps400Response`. The API specification now describes those errors with the shared error models (for example `BatchAnalyzeEmails400Response`, `CreateEmailBatchExport403Response`). No API method returned them; they only matter if your code parsed error bodies into these classes.
- **Unset lists and maps are now `null`:** in the generated models, list and map fields start as `null` instead of empty, so options you do not set are no longer sent (for example `ExportRequest` used to send `"columns":[]`). In responses, a list or map the API leaves out is `null` rather than empty.
- **More tolerant parsing:** response fields added to the API after this SDK was released no longer make parsing fail. They are available through `getAdditionalProperties()` on each model.
- **User-Agent:** requests now send `opportify-sdk-java/<version>` instead of the OpenAPI Generator default.
- The client was regenerated with OpenAPI Generator 7.28.0 (was 7.12.0). Method names and signatures are unchanged; parameters now carry `@Nonnull`/`@Nullable` annotations.

### Upgrading to 0.7.0

TLS certificate and hostname verification can no longer be turned off. `ApiClient.setVerifyingSsl(false)` now throws `UnsupportedOperationException`; `setVerifyingSsl(true)` still works. To reach a host that uses a private or self-signed CA (for example behind a corporate proxy), pass that CA to `ApiClient.setSslCaCert(InputStream)` instead.

## API Reference

### Insights API

All URIs are relative to `https://api.opportify.ai/insights/v1`. Generated classes are in `ai.opportify.client`.

Class | Method | HTTP request | Description
------------ | ------------- | ------------- | -------------
*EmailInsightsApi* | [**analyzeEmail**](docs/EmailInsightsApi.md#analyzeEmail) | **POST** /email/analyze | Analyze Email
*EmailInsightsApi* | [**batchAnalyzeEmails**](docs/EmailInsightsApi.md#batchAnalyzeEmails) | **POST** /email/batch | Batch Analyze Emails
*EmailInsightsApi* | [**createEmailBatchExport**](docs/EmailInsightsApi.md#createEmailBatchExport) | **POST** /email/batch/{jobId}/exports | Create Email Batch Export
*EmailInsightsApi* | [**getEmailBatchExportStatus**](docs/EmailInsightsApi.md#getEmailBatchExportStatus) | **GET** /email/batch/{jobId}/exports/{exportId} | Get Email Batch Export Status
*EmailInsightsApi* | [**getEmailBatchStatus**](docs/EmailInsightsApi.md#getEmailBatchStatus) | **GET** /email/batch/{jobId} | Get Email Batch Status
*IpInsightsApi* | [**analyzeIp**](docs/IpInsightsApi.md#analyzeIp) | **POST** /ip/analyze | Analyze IP
*IpInsightsApi* | [**batchAnalyzeIps**](docs/IpInsightsApi.md#batchAnalyzeIps) | **POST** /ip/batch | Batch Analyze IPs
*IpInsightsApi* | [**createIpBatchExport**](docs/IpInsightsApi.md#createIpBatchExport) | **POST** /ip/batch/{jobId}/exports | Create IP Batch Export
*IpInsightsApi* | [**getIpBatchExportStatus**](docs/IpInsightsApi.md#getIpBatchExportStatus) | **GET** /ip/batch/{jobId}/exports/{exportId} | Get IP Batch Export Status
*IpInsightsApi* | [**getIpBatchStatus**](docs/IpInsightsApi.md#getIpBatchStatus) | **GET** /ip/batch/{jobId} | Get IP Batch Status


#### Insights models

- [AbuseContact](docs/AbuseContact.md)
 - [AddressSignals](docs/AddressSignals.md)
 - [AdminContact](docs/AdminContact.md)
 - [AnalyzeEmail200Response](docs/AnalyzeEmail200Response.md)
 - [AnalyzeEmail400Response](docs/AnalyzeEmail400Response.md)
 - [AnalyzeEmail403Response](docs/AnalyzeEmail403Response.md)
 - [AnalyzeEmail500Response](docs/AnalyzeEmail500Response.md)
 - [AnalyzeEmailRequest](docs/AnalyzeEmailRequest.md)
 - [AnalyzeIp200Response](docs/AnalyzeIp200Response.md)
 - [AnalyzeIp400Response](docs/AnalyzeIp400Response.md)
 - [AnalyzeIpRequest](docs/AnalyzeIpRequest.md)
 - [Asn](docs/Asn.md)
 - [BatchAnalyzeEmails202Response](docs/BatchAnalyzeEmails202Response.md)
 - [BatchAnalyzeEmails400Response](docs/BatchAnalyzeEmails400Response.md)
 - [BatchAnalyzeEmailsRequest](docs/BatchAnalyzeEmailsRequest.md)
 - [BatchAnalyzeIps202Response](docs/BatchAnalyzeIps202Response.md)
 - [BatchAnalyzeIpsRequest](docs/BatchAnalyzeIpsRequest.md)
 - [BlockListed](docs/BlockListed.md)
 - [CreateEmailBatchExport400Response](docs/CreateEmailBatchExport400Response.md)
 - [CreateEmailBatchExport400ResponseOneOf](docs/CreateEmailBatchExport400ResponseOneOf.md)
 - [CreateEmailBatchExport400ResponseOneOf1](docs/CreateEmailBatchExport400ResponseOneOf1.md)
 - [CreateEmailBatchExport403Response](docs/CreateEmailBatchExport403Response.md)
 - [CreateEmailBatchExport404Response](docs/CreateEmailBatchExport404Response.md)
 - [CreateEmailBatchExport409Response](docs/CreateEmailBatchExport409Response.md)
 - [EXPORTNOTFOUND](docs/EXPORTNOTFOUND.md)
 - [EmailDNS](docs/EmailDNS.md)
 - [EmailDomain](docs/EmailDomain.md)
 - [ExportCreatedResponse](docs/ExportCreatedResponse.md)
 - [ExportFilter](docs/ExportFilter.md)
 - [ExportRequest](docs/ExportRequest.md)
 - [ExportStatusResponse](docs/ExportStatusResponse.md)
 - [FORBIDDEN](docs/FORBIDDEN.md)
 - [Geo](docs/Geo.md)
 - [GetEmailBatchExportStatus400Response](docs/GetEmailBatchExportStatus400Response.md)
 - [GetEmailBatchExportStatus404Response](docs/GetEmailBatchExportStatus404Response.md)
 - [GetEmailBatchStatus200Response](docs/GetEmailBatchStatus200Response.md)
 - [GetEmailBatchStatus200ResponseDownloadUrls](docs/GetEmailBatchStatus200ResponseDownloadUrls.md)
 - [GetEmailBatchStatus404Response](docs/GetEmailBatchStatus404Response.md)
 - [GetIpBatchStatus200Response](docs/GetIpBatchStatus200Response.md)
 - [INTERNALERROR](docs/INTERNALERROR.md)
 - [INVALIDDATA](docs/INVALIDDATA.md)
 - [INVALIDEMAIL](docs/INVALIDEMAIL.md)
 - [INVALIDPLAN](docs/INVALIDPLAN.md)
 - [INVALIDTOKEN](docs/INVALIDTOKEN.md)
 - [IPVALIDATIONFAILED](docs/IPVALIDATIONFAILED.md)
 - [JOBNOTFOUND](docs/JOBNOTFOUND.md)
 - [JOBNOTREADY](docs/JOBNOTREADY.md)
 - [MALFORMEDREQUEST](docs/MALFORMEDREQUEST.md)
 - [MANIFESTNOTAVAILABLE](docs/MANIFESTNOTAVAILABLE.md)
 - [NOTFOUND](docs/NOTFOUND.md)
 - [Organization](docs/Organization.md)
 - [QUOTAEXCEEDED](docs/QUOTAEXCEEDED.md)
 - [RiskReportEmail](docs/RiskReportEmail.md)
 - [RiskReportIp](docs/RiskReportIp.md)
 - [TOOMANYREQUESTS](docs/TOOMANYREQUESTS.md)
 - [TechContact](docs/TechContact.md)
 - [TrustedProvider](docs/TrustedProvider.md)
 - [Whois](docs/Whois.md)

### Fraud Protection API

All URIs are relative to `https://api.opportify.ai/intel/v1`. Generated classes are in `ai.opportify.client.fraud`.

Class | Method | HTTP request | Description
------------ | ------------- | ------------- | -------------
*FraudProtectionApi* | [**analyzeFraud**](docs/fraud/FraudProtectionApi.md#analyzeFraud) | **POST** /fraud/analyze | Analyze

#### Fraud Protection models

- [AbuseContact](docs/fraud/AbuseContact.md)
 - [AddressSignals](docs/fraud/AddressSignals.md)
 - [AdminContact](docs/fraud/AdminContact.md)
 - [AnalyzeFraud200Response](docs/fraud/AnalyzeFraud200Response.md)
 - [AnalyzeFraud200ResponseSources](docs/fraud/AnalyzeFraud200ResponseSources.md)
 - [AnalyzeFraud200ResponseSourcesContent](docs/fraud/AnalyzeFraud200ResponseSourcesContent.md)
 - [AnalyzeFraud200ResponseSourcesEmail](docs/fraud/AnalyzeFraud200ResponseSourcesEmail.md)
 - [AnalyzeFraud200ResponseSourcesGeo](docs/fraud/AnalyzeFraud200ResponseSourcesGeo.md)
 - [AnalyzeFraud200ResponseSourcesGeoSignals](docs/fraud/AnalyzeFraud200ResponseSourcesGeoSignals.md)
 - [AnalyzeFraud200ResponseSourcesIp](docs/fraud/AnalyzeFraud200ResponseSourcesIp.md)
 - [AnalyzeFraud200ResponseSourcesSession](docs/fraud/AnalyzeFraud200ResponseSourcesSession.md)
 - [AnalyzeFraud200ResponseSourcesVelocity](docs/fraud/AnalyzeFraud200ResponseSourcesVelocity.md)
 - [AnalyzeFraud400Response](docs/fraud/AnalyzeFraud400Response.md)
 - [AnalyzeFraud402Response](docs/fraud/AnalyzeFraud402Response.md)
 - [AnalyzeFraud403Response](docs/fraud/AnalyzeFraud403Response.md)
 - [AnalyzeFraud429Response](docs/fraud/AnalyzeFraud429Response.md)
 - [AnalyzeFraud500Response](docs/fraud/AnalyzeFraud500Response.md)
 - [AnalyzeFraud502Response](docs/fraud/AnalyzeFraud502Response.md)
 - [AnalyzeFraud504Response](docs/fraud/AnalyzeFraud504Response.md)
 - [AnalyzeFraudRequest](docs/fraud/AnalyzeFraudRequest.md)
 - [Asn](docs/fraud/Asn.md)
 - [BlockListed](docs/fraud/BlockListed.md)
 - [EmailDNS](docs/fraud/EmailDNS.md)
 - [EmailDomain](docs/fraud/EmailDomain.md)
 - [FORBIDDEN](docs/fraud/FORBIDDEN.md)
 - [FraudAnalyzeContentSection](docs/fraud/FraudAnalyzeContentSection.md)
 - [FraudAnalyzeSessionDetectionsInner](docs/fraud/FraudAnalyzeSessionDetectionsInner.md)
 - [FraudVelocityWindow](docs/fraud/FraudVelocityWindow.md)
 - [Geo](docs/fraud/Geo.md)
 - [INVALIDPLAN](docs/fraud/INVALIDPLAN.md)
 - [INVALIDTOKEN](docs/fraud/INVALIDTOKEN.md)
 - [Organization](docs/fraud/Organization.md)
 - [RiskReport](docs/fraud/RiskReport.md)
 - [RiskReportEmail](docs/fraud/RiskReportEmail.md)
 - [RiskReportIp](docs/fraud/RiskReportIp.md)
 - [TechContact](docs/fraud/TechContact.md)
 - [TrustedProvider](docs/fraud/TrustedProvider.md)
 - [Whois](docs/fraud/Whois.md)

## Development

See [DEVELOPMENT.md](DEVELOPMENT.md) for building, testing, regenerating the client from the OpenAPI specification, and releasing.
