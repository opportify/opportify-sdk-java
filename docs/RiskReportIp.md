

# RiskReportIp

### Risk Level Determination This describes how to read the IP risk score (`score`) and the corresponding risk level.  #### What the score means  The IP risk score is a value from **200–1000**. Higher values indicate a higher risk of malicious or fraudulent use of the IP address. The risk level is a fixed, human-readable label for that score. Geolocation (country, region, city) is returned as context only; it does not determine the score.  #### Risk Level Thresholds  The risk level is a static representation of the score, categorized into five distinct levels:  | **Risk Level** | **Score Range**          | **Description**                                                                 | |----------------|--------------------------|---------------------------------------------------------------------------------| | `highest`      | `normalizedScore > 800` | Represents the most critical level of risk. Immediate attention is required. **Extremely high likelihood of malicious IP activity or fraud.**   | | `high`         | `600 < normalizedScore <= 800` | Indicates a high level of risk. Consider mitigation actions promptly. **Strong likelihood of malicious IP activity or fraud.**          | | `medium`       | `400 < normalizedScore <= 600` | Reflects a moderate level of risk. Monitoring and possible action advised.     | | `low`          | `300 < normalizedScore <= 400` | Denotes a low level of risk. Regular monitoring is sufficient.                 | | `lowest`       | `normalizedScore <= 300` | The lowest level of risk. Risk is considered negligible or minimal.            |  #### Usage  Use the score and level to decide how much scrutiny to apply, and read the accompanying signals (such as `baseAnalysis`) to understand why the score was assigned. This supports: - **Risk Monitoring:** Identifying addresses that require immediate attention. - **Action Prioritization:** Guiding mitigation efforts based on the severity of the risk. - **Decision-Making:** Providing clear thresholds for automated and manual workflows.  #### Key Notes 1. **Fixed Thresholds:**   - The level thresholds are fixed and cannot be changed through the API. To use different cut-offs, map `score` to your own internal levels.  ### Response Elements 

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**score** | **Integer** | Risk score on a 200–1000 scale. Higher values indicate higher risk. |  [optional] |
|**level** | **String** | Human-readable risk level for the score. |  [optional] |
|**baseAnalysis** | **List&lt;String&gt;** | The main signals that explain the score. Additional signals may exist outside this array. |  [optional] |



