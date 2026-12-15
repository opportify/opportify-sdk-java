# FraudProtectionApi

All URIs are relative to *https://api.opportify.ai/intel/v1*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**analyzeFraud**](FraudProtectionApi.md#analyzeFraud) | **POST** /fraud/analyze | Analyze |


<a id="analyzeFraud"></a>
# **analyzeFraud**
> AnalyzeFraud200Response analyzeFraud(analyzeFraudRequest)

Analyze

The **Analyze Fraud** endpoint performs a synchronous, multi-signal fraud risk assessment on a form submission. Send mapped submission fields and receive a complete risk report in a single HTTP call.  Five intelligence sources are evaluated in parallel: - **Email:** deliverability, domain reputation, address signals - **IP:** geolocation, connection type, blocklist status - **Content:** gibberish and spam detection on name and message fields - **Session:** behavioral fingerprint derived from the Opportify frontend SDK - **Velocity:** per-identifier submission rate with anomaly detection  At least one of &#x60;email&#x60; or &#x60;userIp&#x60; must be provided.  ### Authentication &amp; Security - **API Key:** Pass your API key in the &#x60;x-opportify-token&#x60; header. - **No Query Parameters:** All fields are transmitted in the request body to prevent PII from appearing in access logs or cached URLs. - **Request body size limit:** 64 KB. Requests exceeding this limit are rejected with a 400 error. 

### Example
```java
// Import classes:
import ai.opportify.client.fraud.ApiClient;
import ai.opportify.client.fraud.ApiException;
import ai.opportify.client.fraud.Configuration;
import ai.opportify.client.fraud.auth.*;
import ai.opportify.client.fraud.models.*;
import ai.opportify.client.fraud.api.FraudProtectionApi;

public class Example {
  public static void main(String[] args) {
    ApiClient defaultClient = Configuration.getDefaultApiClient();
    defaultClient.setBasePath("https://api.opportify.ai/intel/v1");
    
    // Configure API key authorization: opportifyToken
    ApiKeyAuth opportifyToken = (ApiKeyAuth) defaultClient.getAuthentication("opportifyToken");
    opportifyToken.setApiKey("YOUR API KEY");
    // Uncomment the following line to set a prefix for the API key, e.g. "Token" (defaults to null)
    //opportifyToken.setApiKeyPrefix("Token");

    FraudProtectionApi apiInstance = new FraudProtectionApi(defaultClient);
    AnalyzeFraudRequest analyzeFraudRequest = new AnalyzeFraudRequest(); // AnalyzeFraudRequest | 
    try {
      AnalyzeFraud200Response result = apiInstance.analyzeFraud(analyzeFraudRequest);
      System.out.println(result);
    } catch (ApiException e) {
      System.err.println("Exception when calling FraudProtectionApi#analyzeFraud");
      System.err.println("Status code: " + e.getCode());
      System.err.println("Reason: " + e.getResponseBody());
      System.err.println("Response headers: " + e.getResponseHeaders());
      e.printStackTrace();
    }
  }
}
```

### Parameters

| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **analyzeFraudRequest** | [**AnalyzeFraudRequest**](AnalyzeFraudRequest.md)|  | |

### Return type

[**AnalyzeFraud200Response**](AnalyzeFraud200Response.md)

### Authorization

[opportifyToken](../README.md#opportifyToken)

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Fraud analysis completed. |  -  |
| **400** | Malformed or invalid request. |  -  |
| **402** | Quota exceeded. |  -  |
| **403** | Authentication or authorization failure. |  -  |
| **429** | Rate limit exceeded. |  -  |
| **500** | Internal server error. |  -  |
| **502** | Upstream dependency failure. |  -  |
| **504** | Upstream dependency timed out. |  -  |

