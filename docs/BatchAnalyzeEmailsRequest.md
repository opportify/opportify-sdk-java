

# BatchAnalyzeEmailsRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**emails** | **List&lt;String&gt;** | Array of email addresses to analyze. |  |
|**name** | **String** | Optional name for the batch job. |  [optional] |
|**enableAI** | **Boolean** | Include a risk report in each result. Optional; defaults to &#x60;true&#x60; when omitted. Send &#x60;false&#x60; to skip risk scoring. |  [optional] |
|**enableAutoCorrection** | **Boolean** | Controls email auto-correction behavior for batch processing. Default: &#x60;false&#x60;.  - When set to &#x60;true&#x60;: The system will automatically apply corrections when highly confident. The analysis will be performed on corrected email addresses. - When set to &#x60;false&#x60;: The system will still suggest corrections in the results, but the analysis will remain based on the original email addresses provided.  |  [optional] |



