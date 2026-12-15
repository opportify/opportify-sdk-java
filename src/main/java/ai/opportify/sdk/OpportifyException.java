package ai.opportify.sdk;

import ai.opportify.client.ApiException;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Thrown when a call to the Opportify API fails.
 *
 * <p>For an HTTP error, {@link #getStatusCode()} is the response status and {@link #getErrorCode()}
 * the API's {@code errorCode} (for example {@code INVALID_EMAIL} or {@code TOO_MANY_REQUESTS}).
 * When the response has no {@code errorCode}, the code is {@code HTTP_<status>}. When no response
 * was received (network error, timeout), the status code is {@code 0} and the code is {@code
 * REQUEST_ERROR}; the original exception is the {@linkplain #getCause() cause}. When a response
 * arrived but did not match the API spec, the status code is {@code 0} and the code is {@code
 * INVALID_RESPONSE}.
 */
public class OpportifyException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Error code used when no HTTP response was received. */
    public static final String REQUEST_ERROR = "REQUEST_ERROR";

    /** Error code used when a successful response could not be parsed. */
    public static final String INVALID_RESPONSE = "INVALID_RESPONSE";

    private final int statusCode;
    private final String errorCode;
    private final transient Map<String, List<String>> responseHeaders;
    private final String responseBody;

    /**
     * Creates an exception.
     *
     * @param statusCode HTTP status code, or {@code 0} when no response was received
     * @param errorCode API error code, never {@code null}
     * @param message human-readable message
     * @param responseHeaders response headers, may be {@code null}
     * @param responseBody raw response body, may be {@code null}
     * @param cause the underlying exception, may be {@code null}
     */
    public OpportifyException(
            int statusCode,
            String errorCode,
            String message,
            Map<String, List<String>> responseHeaders,
            String responseBody,
            Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
        this.responseHeaders =
                responseHeaders == null
                        ? Collections.<String, List<String>>emptyMap()
                        : Collections.unmodifiableMap(responseHeaders);
        this.responseBody = responseBody;
    }

    /**
     * Converts an exception from the generated Insights client.
     *
     * @param e the exception thrown by the generated client
     * @return the matching {@code OpportifyException}
     */
    public static OpportifyException from(ApiException e) {
        return from(e.getCode(), e.getResponseHeaders(), e.getResponseBody(), e);
    }

    /**
     * Converts an exception from the generated Fraud Protection client.
     *
     * @param e the exception thrown by the generated client
     * @return the matching {@code OpportifyException}
     */
    public static OpportifyException from(ai.opportify.client.fraud.ApiException e) {
        return from(e.getCode(), e.getResponseHeaders(), e.getResponseBody(), e);
    }

    private static OpportifyException from(
            int status, Map<String, List<String>> headers, String body, Exception e) {
        if (status <= 0) {
            String message = e.getMessage();
            if (message == null && e.getCause() != null) {
                message = e.getCause().getMessage();
            }
            return new OpportifyException(
                    0,
                    REQUEST_ERROR,
                    message == null ? "Request failed" : message,
                    headers,
                    body,
                    e);
        }

        String errorCode = null;
        String errorMessage = null;
        JsonObject json = parseObject(body);
        if (json != null) {
            errorCode = firstString(json, "errorCode", "code");
            errorMessage = firstString(json, "errorMessage", "message", "detail", "description");
        }
        if (errorCode == null) {
            errorCode = "HTTP_" + status;
        }
        if (errorMessage == null) {
            errorMessage =
                    body != null && !body.trim().isEmpty()
                            ? body.trim()
                            : "Request failed with HTTP status " + status;
        }
        return new OpportifyException(status, errorCode, errorMessage, headers, body, e);
    }

    static OpportifyException invalidResponse(RuntimeException e) {
        return new OpportifyException(
                0,
                INVALID_RESPONSE,
                "Could not read the API response: " + e.getMessage(),
                null,
                null,
                e);
    }

    /**
     * @return HTTP status code, or {@code 0} when no response was received or it could not be
     *     parsed
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * @return the API's {@code errorCode}, {@code HTTP_<status>} if the response had none,
     *     {@link #REQUEST_ERROR} if no response was received, or {@link #INVALID_RESPONSE} if the
     *     response could not be parsed
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * @return the API's {@code errorMessage}; same as {@link #getMessage()}
     */
    public String getErrorMessage() {
        return getMessage();
    }

    /**
     * @return response headers (empty when no response was received)
     */
    public Map<String, List<String>> getResponseHeaders() {
        return responseHeaders;
    }

    /**
     * @return raw response body, or {@code null}
     */
    public String getResponseBody() {
        return responseBody;
    }

    @Override
    public String toString() {
        return getClass().getName()
                + ": "
                + errorCode
                + (statusCode > 0 ? " (HTTP " + statusCode + ")" : "")
                + ": "
                + getMessage();
    }

    private static JsonObject parseObject(String body) {
        if (body == null || body.trim().isEmpty()) {
            return null;
        }
        try {
            JsonElement element = JsonParser.parseString(body);
            return element.isJsonObject() ? element.getAsJsonObject() : null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String firstString(JsonObject json, String... names) {
        for (String name : names) {
            JsonElement value = json.get(name);
            if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                String text = value.getAsString().trim();
                if (!text.isEmpty()) {
                    return text;
                }
            }
        }
        return null;
    }
}
