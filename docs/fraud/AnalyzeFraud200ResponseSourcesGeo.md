

# AnalyzeFraud200ResponseSourcesGeo

Cross-source geographic consistency check. Present when at least two geographic signals are available (IP geolocation, email domain country, declared `country` field, phone country, or session country). `null` when fewer than two signals can be resolved.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**consistent** | **Boolean** | True when all available geographic signals resolve to the same country code. |  |
|**signals** | [**AnalyzeFraud200ResponseSourcesGeoSignals**](AnalyzeFraud200ResponseSourcesGeoSignals.md) |  |  |
|**riskReport** | [**RiskReport**](RiskReport.md) | Risk report for geographic consistency. Score is elevated when signals are inconsistent. |  |



