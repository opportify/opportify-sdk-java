

# AnalyzeFraud200Response


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**score** | **Integer** | Composite fraud risk score normalized to 200–1000. Always present in the response. |  |
|**level** | **String** | Human-readable risk level derived from &#x60;score&#x60;. Always present in the response. Allowed values: lowest, low, medium, high, highest. |  |
|**factors** | **List&lt;String&gt;** | Top risk factor codes contributing to the composite score. Always present in the response. Each code is prefixed with its source using the format &#x60;source:factor-code&#x60;. Possible source prefixes: &#x60;email&#x60;, &#x60;ip&#x60;, &#x60;content&#x60;, &#x60;session&#x60;, &#x60;velocity&#x60;, &#x60;geo&#x60;. Two unprefixed catch-all codes may also appear: &#x60;no-strong-risk-signals&#x60; (low risk, no notable signals) and &#x60;insufficient-data&#x60; (not enough inputs to score confidently). |  |
|**sources** | [**AnalyzeFraud200ResponseSources**](AnalyzeFraud200ResponseSources.md) |  |  |



