

# AnalyzeFraud200ResponseSourcesContent

Content analysis. `null` when none of `firstName`, `lastName`, `fullName`, `username`, `companyName`, `website`, `subject`, or `message` was supplied.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**names** | [**FraudAnalyzeContentSection**](FraudAnalyzeContentSection.md) | Analysis of name fields (firstName, lastName, fullName, username, companyName). |  [optional] |
|**subject** | [**FraudAnalyzeContentSection**](FraudAnalyzeContentSection.md) | Analysis of subject/title fields. |  [optional] |
|**message** | [**FraudAnalyzeContentSection**](FraudAnalyzeContentSection.md) | Analysis of message/body fields. |  [optional] |
|**riskReport** | [**RiskReport**](RiskReport.md) | Risk report for content signals. Present when content fields were supplied. |  [optional] |



