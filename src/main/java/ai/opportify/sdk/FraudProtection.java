package ai.opportify.sdk;

import ai.opportify.client.fraud.ApiClient;
import ai.opportify.client.fraud.ApiException;
import ai.opportify.client.fraud.api.FraudProtectionApi;
import ai.opportify.client.fraud.auth.ApiKeyAuth;
import ai.opportify.client.fraud.model.AnalyzeFraud200Response;
import ai.opportify.client.fraud.model.AnalyzeFraudRequest;
import com.google.gson.JsonParseException;
import java.util.Objects;

/**
 * Fraud Protection: one advisory risk score for a form submission, from email, IP, content,
 * session and velocity signals together.
 *
 * <pre>{@code
 * FraudProtection fraudProtection = new FraudProtection("YOUR-API-KEY");
 * AnalyzeFraud200Response result = fraudProtection.analyze(new AnalyzeFraudRequest()
 *     .email("someone@example.com")
 *     .userIp("203.0.113.10")
 *     .origin("www.example.com")
 *     .submissionType("registration"));
 * }</pre>
 *
 * <p>Requests go to {@code https://api.opportify.ai/intel/v1} by default. Every method throws
 * {@link OpportifyException} (unchecked) when the call fails. In a multithreaded application,
 * create one instance per thread, and do not change its settings while requests are in flight.
 */
public final class FraudProtection {

    static final String DEFAULT_PREFIX = "intel";

    private final ApiClient apiClient;
    private final FraudProtectionApi api;
    private String host = ClientSupport.DEFAULT_HOST;
    private String prefix = DEFAULT_PREFIX;
    private String version = ClientSupport.DEFAULT_VERSION;

    /**
     * Creates a client for the production API ({@code https://api.opportify.ai/intel/v1}).
     *
     * @param apiKey your Opportify API key
     * @throws IllegalArgumentException if {@code apiKey} is null or blank
     */
    public FraudProtection(String apiKey) {
        String key = ClientSupport.requireText(apiKey, "apiKey");
        this.apiClient = new ApiClient();
        ((ApiKeyAuth) apiClient.getAuthentication(ClientSupport.AUTH_NAME)).setApiKey(key);
        this.api = new FraudProtectionApi(apiClient);
        updateBasePath();
    }

    /**
     * Creates a client on top of a Fraud Protection {@link ApiClient} you configured yourself
     * (API key, base path, HTTP client). The host, prefix and version setters still work and
     * replace its base path.
     *
     * @param apiClient a configured generated client from {@code ai.opportify.client.fraud}
     */
    public FraudProtection(ApiClient apiClient) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.api = new FraudProtectionApi(apiClient);
    }

    /**
     * Sets the API host. Default {@code https://api.opportify.ai}.
     *
     * @param host scheme and host, for example {@code https://api.opportify.ai}
     * @return this instance
     */
    public FraudProtection setHost(String host) {
        this.host = ClientSupport.requireText(host, "host");
        updateBasePath();
        return this;
    }

    /**
     * Sets the path prefix. Default {@code intel}.
     *
     * @param prefix path prefix, may be empty
     * @return this instance
     */
    public FraudProtection setPrefix(String prefix) {
        this.prefix = prefix == null ? "" : prefix;
        updateBasePath();
        return this;
    }

    /**
     * Sets the API version. Default {@code v1}.
     *
     * @param version API version, may be empty
     * @return this instance
     */
    public FraudProtection setVersion(String version) {
        this.version = version == null ? "" : version;
        updateBasePath();
        return this;
    }

    /**
     * @return the base URL requests are sent to, for example {@code
     *     https://api.opportify.ai/intel/v1}
     */
    public String getBasePath() {
        return apiClient.getBasePath();
    }

    /**
     * Gives access to the underlying generated client, for settings this class does not cover
     * (timeouts, proxies, a custom {@code OkHttpClient}, a private CA).
     *
     * @return the {@link ApiClient} used by this instance
     */
    public ApiClient getApiClient() {
        return apiClient;
    }

    /**
     * Analyzes a submission by email address and IP address only.
     *
     * @param email the email address, or {@code null}
     * @param userIp the IPv4 or IPv6 address of the user, or {@code null}
     * @return the risk assessment
     * @throws IllegalArgumentException if both are null or blank
     * @throws OpportifyException if the call fails
     */
    public AnalyzeFraud200Response analyze(String email, String userIp) {
        AnalyzeFraudRequest request = new AnalyzeFraudRequest();
        if (!ClientSupport.isBlank(email)) {
            request.email(email.trim());
        }
        if (!ClientSupport.isBlank(userIp)) {
            request.userIp(userIp.trim());
        }
        return analyze(request);
    }

    /**
     * Analyzes a form submission.
     *
     * @param request the submission fields. At least one of {@code email} or {@code userIp} is
     *     required, and {@code origin} is required when {@code opportifyToken} is set.
     * @return the risk assessment
     * @throws IllegalArgumentException if the request breaks the rules above
     * @throws OpportifyException if the call fails
     */
    public AnalyzeFraud200Response analyze(AnalyzeFraudRequest request) {
        ClientSupport.requireNonNull(request, "request");
        if (ClientSupport.isBlank(request.getEmail())
                && ClientSupport.isBlank(request.getUserIp())) {
            throw new IllegalArgumentException("At least one of email or userIp is required.");
        }
        if (!ClientSupport.isBlank(request.getOpportifyToken())
                && ClientSupport.isBlank(request.getOrigin())) {
            throw new IllegalArgumentException("origin is required when opportifyToken is set.");
        }
        try {
            return api.analyzeFraud(request);
        } catch (ApiException e) {
            throw OpportifyException.from(e);
        } catch (JsonParseException | IllegalArgumentException e) {
            throw OpportifyException.invalidResponse(e);
        }
    }

    private void updateBasePath() {
        apiClient.setBasePath(ClientSupport.basePath(host, prefix, version));
    }
}
