

# FraudAnalyzeContentSection

Analysis results for a single content section (names, subject, or message).

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**gibberishScore** | **BigDecimal** | Gibberish probability score between 0 and 1. |  [optional] |
|**isGibberish** | **Boolean** | True when the text appears synthetically generated or incoherent. |  [optional] |
|**spamScore** | **BigDecimal** | Spam probability score between 0 and 1. Present for subject and message sections. |  [optional] |
|**isSpam** | **Boolean** | True when the content matches known spam patterns. Present for subject and message sections. |  [optional] |
|**language** | **String** | Detected language of the text content (BCP 47 tag). Present when language detection is possible. |  [optional] |



