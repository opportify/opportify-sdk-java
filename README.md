# Opportify SDK for Java

Official Java SDK for the [Opportify](https://www.opportify.ai?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem) Insights API: **Email Insights** and **IP Insights** for fraud prevention, lead quality and security.

[Sign Up Free](https://www.opportify.ai?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem)

## Table of Contents

- [Overview](#overview)
- [Requirements](#requirements)
- [Installation](#installation)
- [Getting Started](#getting-started)
  - [Email Insights](#email-insights)
  - [IP Insights](#ip-insights)
- [Batch Analysis](#batch-analysis)
- [Batch Exports](#batch-exports)
- [Handling Errors](#handling-errors)
- [Configuration](#configuration)
- [Using the Generated Client Directly](#using-the-generated-client-directly)
- [Upgrading](#upgrading)
- [API Reference](#api-reference)
- [Development](#development)

## Overview

The **Opportify Insights API** gives you real-time risk intelligence on email addresses and IP addresses.

- **Email Insights**: syntax validation, email type (free, disposable, private), live deliverability checks (reachable, deliverable, catch-all, mailbox full), auto-correction of common typos, role and no-reply detection, SPF/DKIM/DMARC and domain enrichment, and a risk score from 200 to 1000.
- **IP Insights**: connection type (wired, mobile, enterprise, satellite, VPN, cloud provider, open proxy, Tor), geolocation, WHOIS, trusted provider recognition, blocklist reports, and a risk score from 200 to 1000.
- **Batch analysis and exports** for both: submit a list, a text file or a CSV/TSV/XLSX upload, track the job, and download the results or a filtered export.

All requests go to `https://api.opportify.ai/insights/v1` and are authenticated with your API key in the `x-opportify-token` header. See the [Email Insights](https://www.opportify.ai/products/email-insights?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem) and [IP Insights](https://www.opportify.ai/products/ip-insights?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem) product pages and [pricing](https://www.opportify.ai/pricing?utm_source=opportify-sdk-java&utm_medium=readme&utm_campaign=developer-ecosystem).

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

The `ai.opportify.sdk` package has one class per product. Each takes your API key and returns the typed response models from `ai.opportify.client.model`.

### Email Insights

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

### IP Insights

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

Every method throws `ai.opportify.sdk.OpportifyException`, an unchecked exception, when a call fails:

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

Invalid arguments (a blank API key, job ID or email, a missing file) throw `IllegalArgumentException` before any request is sent.

## Configuration

```java
EmailInsights emailInsights = new EmailInsights("YOUR-API-KEY")
        .setHost("https://api.opportify.ai")  // default
        .setPrefix("insights")                // default
        .setVersion("v1");                    // default
```

For anything else, such as timeouts, a proxy, or trusting a private CA, configure the underlying generated client:

```java
import ai.opportify.client.ApiClient;

ApiClient apiClient = emailInsights.getApiClient();
apiClient.setConnectTimeout(10_000);
apiClient.setReadTimeout(30_000);
```

You can also build an `ApiClient` yourself (API key, base path and `OkHttpClient`) and pass it to `new EmailInsights(apiClient)`.

TLS certificate and hostname verification is always on (see [Upgrading to 0.7.0](#upgrading-to-070)).

It is recommended to create one `EmailInsights` or `IpInsights` instance per thread in a multithreaded application, and not to change its settings while requests are in flight.

## Using the Generated Client Directly

`EmailInsights` and `IpInsights` are a thin layer over the client generated from the OpenAPI specification in `ai.opportify.client`. You can use it directly, for example for asynchronous calls (`analyzeEmailAsync`) or to read response headers (`analyzeEmailWithHttpInfo`):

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

- **New:** `ai.opportify.sdk.EmailInsights`, `ai.opportify.sdk.IpInsights` and `OpportifyException`, a simpler way to call the API (see [Getting Started](#getting-started)). The generated client in `ai.opportify.client` still works as before.
- **Removed models:** `BatchAnalyzeEmails401Response`, `BatchAnalyzeEmails402Response`, `BatchAnalyzeEmails403Response`, `BatchAnalyzeEmails413Response`, `BatchAnalyzeEmails429Response` and `BatchAnalyzeIps400Response`. The API specification now describes those errors with the shared error models (for example `BatchAnalyzeEmails400Response`, `CreateEmailBatchExport403Response`). No API method returned them; they only matter if your code parsed error bodies into these classes.
- **More tolerant parsing:** response fields added to the API after this SDK was released no longer make parsing fail. They are available through `getAdditionalProperties()` on each model.
- **User-Agent:** requests now send `opportify-sdk-java/<version>` instead of the OpenAPI Generator default.
- The client was regenerated with OpenAPI Generator 7.28.0 (was 7.12.0). Method names and signatures are unchanged; parameters now carry `@Nonnull`/`@Nullable` annotations.

### Upgrading to 0.7.0

TLS certificate and hostname verification can no longer be turned off. `ApiClient.setVerifyingSsl(false)` now throws `UnsupportedOperationException`; `setVerifyingSsl(true)` still works. To reach a host that uses a private or self-signed CA (for example behind a corporate proxy), pass that CA to `ApiClient.setSslCaCert(InputStream)` instead.

## API Reference

All URIs are relative to `https://api.opportify.ai/insights/v1`.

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


### Models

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

## Development

See [DEVELOPMENT.md](DEVELOPMENT.md) for building, testing, regenerating the client from the OpenAPI specification, and releasing.
