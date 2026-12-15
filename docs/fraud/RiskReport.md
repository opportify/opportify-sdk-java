

# RiskReport

Risk report containing a score from 200–1000, a human-readable risk level, and the factor codes that contributed to the score. Higher values indicate higher risk.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**score** | **Integer** | Risk score normalized to a range of 200–1000. |  [optional] |
|**level** | **String** | Static representation of the risk level. Allowed values: lowest, low, medium, high, highest. |  [optional] |
|**baseAnalysis** | **List&lt;String&gt;** | Factor codes that contributed to the score. |  [optional] |



