

# AnalyzeFraud200ResponseSourcesGeoSignals

ISO 3166-1 alpha-2 country codes from each geographic signal. `null` when the signal is unavailable.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**ipCountry** | **String** | Country from IP geolocation. |  [optional] |
|**phoneCountry** | **String** | Country from phone number registration data. |  [optional] |
|**emailDomainCountry** | **String** | Country inferred from email domain registration. |  [optional] |
|**sessionCountry** | **String** | Country from the session source IP (behavioral data). |  [optional] |
|**declaredCountry** | **String** | Country from the &#x60;country&#x60; request field (ISO 3166-1 alpha-2). |  [optional] |



