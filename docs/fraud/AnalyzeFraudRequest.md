

# AnalyzeFraudRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**email** | **String** | Email address associated with the submission. At least one of &#x60;email&#x60; or &#x60;userIp&#x60; is required. |  [optional] |
|**phone1** | **String** | Primary phone number in E.164 format. |  [optional] |
|**phone2** | **String** | Secondary or alternate phone number in E.164 format. |  [optional] |
|**userIp** | **String** | IPv4 or IPv6 address of the submitting user. At least one of &#x60;email&#x60; or &#x60;userIp&#x60; is required. |  [optional] |
|**firstName** | **String** | First name of the submitter. |  [optional] |
|**lastName** | **String** | Last name of the submitter. |  [optional] |
|**fullName** | **String** | Full name of the submitter when first and last are not split. |  [optional] |
|**username** | **String** | Requested username or handle. |  [optional] |
|**companyName** | **String** | Company or organization name provided by the submitter. |  [optional] |
|**website** | **String** | Website URL provided by the submitter. |  [optional] |
|**subject** | **String** | Subject line for contact or support forms. |  [optional] |
|**message** | **String** | Free-text message body of the submission. |  [optional] |
|**address1** | **String** | Primary street address. |  [optional] |
|**address2** | **String** | Apartment, suite, or unit number. |  [optional] |
|**city** | **String** | City of the submitter. |  [optional] |
|**region** | **String** | State, province, or region code. |  [optional] |
|**country** | **String** | ISO 3166-1 alpha-2 country code. |  [optional] |
|**postalCode** | **String** | Postal or ZIP code. |  [optional] |
|**origin** | **String** | Hostname of the page where the form was submitted (hostname only — no protocol, path, or port). Required when &#x60;opportifyToken&#x60; is provided. |  [optional] |
|**submissionType** | **String** | Identifies the semantic type of the form or action being analyzed. If provided, this value may influence the risk assessment and allows specific rules to be applied based on your account configuration (e.g., webhook conditions and notification filters). Recommended values: registration, signup, login, trial, contactForm, checkout, leadCapture, subscription, support. Custom values are also accepted — the field is a free-form string with a maximum length of 50 characters. The value is trimmed and stored as part of the analysis record, making it available for filtering and reporting in the dashboard. |  [optional] |
|**formData** | **Map&lt;String, String&gt;** | Flat map of additional form fields, analyzed for content quality. Values must be strings: numbers, booleans, arrays and nested objects are rejected with 400. Maximum 20 keys, key length up to 100 characters, value length up to 512 characters. Empty values are dropped. Reserved keys carry the visitor&#39;s request context and are not treated as form content: &#x60;user_agent&#x60; (the visitor&#39;s User-Agent header, scored), &#x60;accept_language&#x60; and &#x60;referer&#x60; (stored, not scored; send the referer without query string or fragment), and &#x60;sec_ch_ua&#x60;, &#x60;sec_ch_ua_platform&#x60; and &#x60;sec_ch_ua_mobile&#x60; (the visitor&#39;s Client Hints headers, scored only when they contradict &#x60;user_agent&#x60;; send them only when present). Without an opportifyToken, &#x60;user_agent&#x60; and &#x60;userIp&#x60; are also used to rebuild the device and network fingerprints. &#x60;source_ip&#x60; is not scored: send the address in &#x60;userIp&#x60;. |  [optional] |
|**opportifyToken** | **String** | Token issued by the Opportify frontend SDK. Carries session fingerprint and behavioral signals. Required for session source analysis. This is distinct from the &#x60;x-opportify-token&#x60; API key header used for authentication. |  [optional] |
|**opportifyFormUUID** | **String** | UUID identifying the specific form configured in the Opportify dashboard. |  [optional] |



