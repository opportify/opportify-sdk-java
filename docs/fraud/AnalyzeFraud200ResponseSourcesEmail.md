

# AnalyzeFraud200ResponseSourcesEmail

Full Email Insights response. Present when `email` was supplied.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**emailAddress** | **String** | Normalized email address returned by the service (always lower-case). |  |
|**emailProvider** | **String** | Provider slug derived from the domain, or &#x60;unknown&#x60; when not classified. |  |
|**emailType** | **String** | Email classification based on provider and enrichment signals. Allowed values: &#x60;private&#x60;, &#x60;free&#x60;, &#x60;disposable&#x60;, &#x60;unknown&#x60;. |  |
|**isDeliverable** | **String** | Checks if the email address exists and is deliverable using SMTP handshake simulation. Allowed values: &#x60;yes&#x60;, &#x60;no&#x60;, &#x60;unknown&#x60;. |  |
|**isCatchAll** | **Boolean** | Determines if the email domain is configured as a catch-all. |  |
|**isMailboxFull** | **Boolean** | Determines if the mailbox associated with the email is full. |  |
|**isReachable** | **Boolean** | Confirms if the email domain has valid MX DNS records using DNS lookup. |  |
|**isFormatValid** | **Boolean** | Indicates if the email address meets syntax validation rules. |  |
|**emailCorrection** | **String** | The corrected email address when the system is highly confident about a typo or misspelling. Empty string when no correction is needed. |  |
|**emailAutoCorrectedFrom** | **String** | The original email address before auto-correction was applied. Present only when auto-correction was applied. |  [optional] |
|**addressSignals** | [**AddressSignals**](AddressSignals.md) | Local-part parsing details for the analyzed address. |  |
|**emailDNS** | [**EmailDNS**](EmailDNS.md) |  |  |
|**riskReport** | [**RiskReportEmail**](RiskReportEmail.md) | Risk report from Email Insights analysis. |  [optional] |
|**domain** | [**EmailDomain**](EmailDomain.md) | Domain summary derived from enrichment providers. |  [optional] |



