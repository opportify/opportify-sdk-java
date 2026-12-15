

# AnalyzeFraud200ResponseSources

Per-signal analysis results. `email` and `ip` are present only when the corresponding input field was supplied and omitted otherwise. `content`, `session`, `velocity`, and `geo` are always present as keys but may be `null` when the required inputs or signals were not available.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**email** | [**AnalyzeFraud200ResponseSourcesEmail**](AnalyzeFraud200ResponseSourcesEmail.md) |  |  [optional] |
|**ip** | [**AnalyzeFraud200ResponseSourcesIp**](AnalyzeFraud200ResponseSourcesIp.md) |  |  [optional] |
|**content** | [**AnalyzeFraud200ResponseSourcesContent**](AnalyzeFraud200ResponseSourcesContent.md) |  |  [optional] |
|**session** | [**AnalyzeFraud200ResponseSourcesSession**](AnalyzeFraud200ResponseSourcesSession.md) |  |  [optional] |
|**velocity** | [**AnalyzeFraud200ResponseSourcesVelocity**](AnalyzeFraud200ResponseSourcesVelocity.md) |  |  [optional] |
|**geo** | [**AnalyzeFraud200ResponseSourcesGeo**](AnalyzeFraud200ResponseSourcesGeo.md) |  |  [optional] |



