package ai.opportify.sdk;

import ai.opportify.client.ApiClient;
import ai.opportify.client.ApiException;
import ai.opportify.client.auth.ApiKeyAuth;
import com.google.gson.JsonParseException;
import java.io.File;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Shared plumbing for {@link EmailInsights} and {@link IpInsights}. Not part of the public API. */
abstract class InsightsClient {

    static final String DEFAULT_HOST = "https://api.opportify.ai";
    static final String DEFAULT_PREFIX = "insights";
    static final String DEFAULT_VERSION = "v1";

    private static final String AUTH_NAME = "opportifyToken";

    final ApiClient apiClient;
    private String host = DEFAULT_HOST;
    private String prefix = DEFAULT_PREFIX;
    private String version = DEFAULT_VERSION;

    InsightsClient(String apiKey) {
        this(newApiClient(apiKey));
        updateBasePath();
    }

    InsightsClient(ApiClient apiClient) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
    }

    private static ApiClient newApiClient(String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("apiKey must not be empty");
        }
        ApiClient client = new ApiClient();
        ((ApiKeyAuth) client.getAuthentication(AUTH_NAME)).setApiKey(apiKey.trim());
        return client;
    }

    final void setHostValue(String host) {
        this.host = requireText(host, "host");
        updateBasePath();
    }

    final void setPrefixValue(String prefix) {
        this.prefix = prefix == null ? "" : prefix;
        updateBasePath();
    }

    final void setVersionValue(String version) {
        this.version = version == null ? "" : version;
        updateBasePath();
    }

    /**
     * @return the base URL requests are sent to, for example {@code
     *     https://api.opportify.ai/insights/v1}
     */
    public String getBasePath() {
        return apiClient.getBasePath();
    }

    /**
     * Gives access to the underlying generated client, for settings the wrapper does not cover
     * (timeouts, proxies, a custom {@code OkHttpClient}, a private CA).
     *
     * @return the {@link ApiClient} used by this instance
     */
    public ApiClient getApiClient() {
        return apiClient;
    }

    private void updateBasePath() {
        StringBuilder url = new StringBuilder(stripSlashes(host, true));
        for (String segment : new String[] {prefix, version}) {
            String clean = stripSlashes(segment, false);
            if (!clean.isEmpty()) {
                url.append('/').append(clean);
            }
        }
        apiClient.setBasePath(url.toString());
    }

    private static String stripSlashes(String value, boolean trailingOnly) {
        String result = value.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        while (!trailingOnly && result.startsWith("/")) {
            result = result.substring(1);
        }
        return result;
    }

    static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
        return value.trim();
    }

    static File requireFile(File file) {
        if (file == null || !file.isFile()) {
            throw new IllegalArgumentException("file must be an existing file: " + file);
        }
        return file;
    }

    static <T> T requireNonNull(T value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " must not be null");
        }
        return value;
    }

    /** A call to the generated client. */
    interface ApiCall<T> {
        T call() throws ApiException;
    }

    static <T> T execute(ApiCall<T> call) {
        try {
            return call.call();
        } catch (ApiException e) {
            throw OpportifyException.from(e);
        } catch (JsonParseException | IllegalArgumentException e) {
            // The generated models reject a response that does not match the spec (for example
            // a missing required field). Report it like any other failed call.
            throw new OpportifyException(
                    0,
                    OpportifyException.INVALID_RESPONSE,
                    "Could not read the API response: " + e.getMessage(),
                    null,
                    null,
                    e);
        }
    }

    /**
     * Sends a POST with a body type the generated client does not expose (multipart upload or
     * plain text), reusing its authentication, base URL and JSON handling.
     */
    final <T> T post(
            String path,
            String contentType,
            Object body,
            Map<String, Object> formParams,
            Type returnType) {
        return execute(
                () -> {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Accept", "application/json");
                    headers.put("Content-Type", contentType);
                    List<ai.opportify.client.Pair> noParams = Collections.emptyList();
                    okhttp3.Call call =
                            apiClient.buildCall(
                                    null,
                                    path,
                                    "POST",
                                    noParams,
                                    noParams,
                                    body,
                                    headers,
                                    new HashMap<String, String>(),
                                    formParams == null
                                            ? new HashMap<String, Object>()
                                            : formParams,
                                    new String[] {AUTH_NAME},
                                    null);
                    return apiClient.<T>execute(call, returnType).getData();
                });
    }
}
