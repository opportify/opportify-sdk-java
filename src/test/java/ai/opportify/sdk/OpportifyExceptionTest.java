package ai.opportify.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.opportify.client.ApiException;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class OpportifyExceptionTest {

    private static final Map<String, List<String>> NO_HEADERS = Collections.emptyMap();

    @Test
    public void readsErrorCodeAndMessage() {
        OpportifyException e =
                OpportifyException.from(
                        new ApiException(
                                403,
                                NO_HEADERS,
                                "{\"errorCode\":\"TOO_MANY_REQUESTS\",\"errorMessage\":\"Slow down\"}"));
        assertEquals(403, e.getStatusCode());
        assertEquals("TOO_MANY_REQUESTS", e.getErrorCode());
        assertEquals("Slow down", e.getMessage());
        assertTrue(e.toString().contains("TOO_MANY_REQUESTS (HTTP 403)"));
    }

    @Test
    public void acceptsAlternativeFieldNames() {
        OpportifyException e =
                OpportifyException.from(
                        new ApiException(
                                400, NO_HEADERS, "{\"code\":\"BAD\",\"message\":\"Bad input\"}"));
        assertEquals("BAD", e.getErrorCode());
        assertEquals("Bad input", e.getMessage());
    }

    @Test
    public void fallsBackWhenBodyIsEmpty() {
        OpportifyException e = OpportifyException.from(new ApiException(500, NO_HEADERS, ""));
        assertEquals("HTTP_500", e.getErrorCode());
        assertEquals("Request failed with HTTP status 500", e.getMessage());
    }

    @Test
    public void networkFailureIsRequestError() {
        IOException cause = new IOException("connection refused");
        ApiException apiException = new ApiException(cause);
        OpportifyException e = OpportifyException.from(apiException);
        assertEquals(0, e.getStatusCode());
        assertEquals(OpportifyException.REQUEST_ERROR, e.getErrorCode());
        assertTrue(e.getMessage().contains("connection refused"), e.getMessage());
        assertSame(apiException, e.getCause());
    }
}
