

# RiskReportEmail

### Risk Level Determination This describes how to read the email risk score (`score`) and the corresponding risk level.  #### What the score means  Email Insights uses an explainable risk engine. The email risk score is a value from **200–1000**. Higher values indicate a higher risk of bounce, abuse, or fraudulent use of the address. The risk level is a fixed, human-readable label for that score. Each report includes reason codes (`baseAnalysis`) that explain the main signals behind the score.  #### Risk Level Thresholds  The risk level is a static representation of the score, categorized into five distinct levels:  | **Risk Level** | **Score Range**          | **Description**                                                                 | |----------------|--------------------------|---------------------------------------------------------------------------------| | `highest`      | `normalizedScore > 800` | Represents the most critical level of risk. Immediate attention is required. **Extremely high likelihood of immediate bounce or fraud.**   | | `high`         | `600 < normalizedScore <= 800` | Indicates a high level of risk. Consider mitigation actions promptly. **Strong likelihood of immediate bounce or fraud.**          | | `medium`       | `400 < normalizedScore <= 600` | Reflects a moderate level of risk. Monitoring and possible action advised.     | | `low`          | `300 < normalizedScore <= 400` | Denotes a low level of risk. Regular monitoring is sufficient.                 | | `lowest`       | `normalizedScore <= 300` | The lowest level of risk. Risk is considered negligible or minimal.            |  #### Usage  Use the score and level to decide how much scrutiny to apply, and read the accompanying signals to understand why the score was assigned. This supports: - **Risk Monitoring:** Identifying addresses that require immediate attention. - **Action Prioritization:** Guiding mitigation efforts based on the severity of the risk. - **Decision-Making:** Providing clear thresholds for automated and manual workflows.  #### Key Notes 1. **Fixed Thresholds:**   - The level thresholds are fixed and cannot be changed through the API. To use different cut-offs, map `score` to your own internal levels.  2. **High-risk conditions:**   - Certain high-risk conditions, including disposable domains, undeliverable states, missing MX records, and no-reply detections (flagged as `noreply-detected`), are never scored as low risk.  ### Response Elements 

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**score** | **Integer** | Risk score on a 200–1000 scale. Higher values indicate higher risk. |  [optional] |
|**level** | **String** | Static representation of the risk level bucket aligned to the score range. Allowed values: &#x60;highest&#x60;, &#x60;high&#x60;, &#x60;medium&#x60;, &#x60;low&#x60;, &#x60;lowest&#x60;. Example: &#x60;highest&#x60;.  |  [optional] |
|**baseAnalysis** | **List&lt;String&gt;** | The main signals that explain the score. Additional signals may exist outside this array. |  [optional] |



