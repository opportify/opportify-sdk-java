

# AnalyzeFraud200ResponseSourcesSession

Behavioral session intelligence derived from the Opportify frontend SDK token. Present when `opportifyToken` was supplied.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**clientId** | **String** | Persistent device fingerprint identifier. |  [optional] |
|**sessionId** | **String** | Session-scoped identifier for the current browser session. |  [optional] |
|**fuuid** | **String** | UUID of the form as stored in the session record (raw field name from the SDK). |  [optional] |
|**tokenAge** | **BigDecimal** | Age of the SDK-issued token in seconds at the time of submission. |  [optional] |
|**tokenValid** | **Boolean** | Whether the token passed cryptographic verification. |  [optional] |
|**detections** | [**List&lt;FraudAnalyzeSessionDetectionsInner&gt;**](FraudAnalyzeSessionDetectionsInner.md) | Behavioral detection results aggregated from the session and its associated event records, deduplicated by name. Each element is a name/value pair. Example detection names: hpot (honeypot triggered), bdet (bot interaction), bagt (automation tool), speed-typing, mouse-stuck, device-fingerprint-drift, ua-mismatch, gibd (client-side gibberish).  |  [optional] |
|**score** | **Integer** | Composite session risk score normalized to 200–1000. Present when behavioral analysis produced a session risk score. |  [optional] |
|**level** | **String** | Risk level derived from session behavioral analysis. Allowed values: lowest, low, medium, high, highest. |  [optional] |
|**factors** | **List&lt;String&gt;** | Factor codes contributing to the session risk score. Values follow the &#x60;session:factor-code&#x60; format. |  [optional] |
|**eventCount** | **Integer** | Number of telemetry events recorded for this session. |  [optional] |
|**riskReport** | [**RiskReport**](RiskReport.md) | Risk report from session behavioral analysis. |  [optional] |



