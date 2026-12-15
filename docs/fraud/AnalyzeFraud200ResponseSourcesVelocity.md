

# AnalyzeFraud200ResponseSourcesVelocity

Submission rate per identifier type over sliding windows. Always evaluated when identifiers are provided.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**emailSubmissions** | [**FraudVelocityWindow**](FraudVelocityWindow.md) |  |  |
|**ipSubmissions** | [**FraudVelocityWindow**](FraudVelocityWindow.md) |  |  |
|**phoneSubmissions** | [**FraudVelocityWindow**](FraudVelocityWindow.md) |  |  |
|**anomaly** | **Boolean** | True when any identifier&#39;s submission rate exceeds the configured anomaly threshold. |  |
|**riskReport** | [**RiskReport**](RiskReport.md) | Risk report for velocity signals. Score is elevated when &#x60;anomaly&#x60; is &#x60;true&#x60;. |  |



