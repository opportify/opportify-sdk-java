

# AnalyzeFraud200ResponseSourcesIp

Full IP Insights response. Present when `userIp` was supplied.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**ipAddress** | **String** | The analyzed IP address. |  |
|**ipAddressNumber** | **Integer** | Numeric representation of the IP address. |  |
|**ipType** | **String** | Type of the IP address (IPv4 or IPv6). |  |
|**ipCidr** | **String** | CIDR notation of the IP address. |  |
|**connectionType** | **String** | The type of connection associated with the IP address. Allowed values: &#x60;wired&#x60;, &#x60;mobile&#x60;, &#x60;enterprise&#x60;, &#x60;satellite&#x60;, &#x60;vpn&#x60;, &#x60;cloud-provider&#x60;, &#x60;open-proxy&#x60;, &#x60;tor&#x60;. |  |
|**hostReverse** | **String** | Real time reverse DNS lookup result for the IP address. |  |
|**geo** | [**Geo**](Geo.md) |  |  |
|**whois** | [**Whois**](Whois.md) |  |  |
|**trustedProvider** | [**TrustedProvider**](TrustedProvider.md) |  |  |
|**blocklisted** | [**BlockListed**](BlockListed.md) |  |  |
|**riskReport** | [**RiskReportIp**](RiskReportIp.md) | Risk report from IP Insights analysis. |  |



