package ai.opportify.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.opportify.client.fraud.model.AnalyzeFraud200Response;
import ai.opportify.client.fraud.model.AnalyzeFraudRequest;
import java.io.IOException;
import java.util.Collections;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FraudProtectionTest {

    private MockWebServer server;
    private FraudProtection fraudProtection;

    @BeforeEach
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        fraudProtection = new FraudProtection("test-key").setHost(server.url("/").toString());
    }

    @AfterEach
    public void tearDown() throws IOException {
        server.shutdown();
    }

    private void respond(int status, String json) {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(status)
                        .setHeader("Content-Type", "application/json")
                        .setBody(json));
    }

    @Test
    public void usesProductionBasePathByDefault() {
        assertEquals("https://api.opportify.ai/intel/v1", new FraudProtection("k").getBasePath());
    }

    @Test
    public void buildsBasePathFromHostPrefixAndVersion() {
        FraudProtection client =
                new FraudProtection("k")
                        .setHost("https://example.test/")
                        .setPrefix("/custom/")
                        .setVersion("v2");
        assertEquals("https://example.test/custom/v2", client.getBasePath());
    }

    @Test
    public void rejectsBlankApiKey() {
        assertThrows(IllegalArgumentException.class, () -> new FraudProtection(""));
    }

    @Test
    public void analyzeSendsSubmissionWithApiKeyHeader() throws Exception {
        respond(200, Fixtures.withUnknownField(Fixtures.load("analyze-fraud.json")));

        AnalyzeFraud200Response result =
                fraudProtection.analyze(
                        new AnalyzeFraudRequest()
                                .email("someone@example.com")
                                .userIp("203.0.113.10")
                                .firstName("Jane")
                                .lastName("Doe")
                                .origin("www.example.com")
                                .submissionType("registration")
                                .formData(Collections.singletonMap("company_size", "11-50")));

        assertEquals(Integer.valueOf(780), result.getScore());
        assertEquals("high", result.getLevel());
        assertEquals("some-email@domain.com", result.getSources().getEmail().getEmailAddress());
        assertEquals(
                Boolean.TRUE, result.getSources().getEmail().getEmailDNS().getMxRelay());
        assertTrue(result.getAdditionalProperties().containsKey("fieldAddedLater"));

        RecordedRequest request = server.takeRequest();
        assertEquals("POST", request.getMethod());
        assertEquals("/intel/v1/fraud/analyze", request.getPath());
        assertEquals("test-key", request.getHeader("x-opportify-token"));
        String body = request.getBody().readUtf8();
        assertTrue(body.contains("\"email\":\"someone@example.com\""), body);
        assertTrue(body.contains("\"userIp\":\"203.0.113.10\""), body);
        assertTrue(body.contains("\"submissionType\":\"registration\""), body);
        assertTrue(body.contains("\"formData\":{\"company_size\":\"11-50\"}"), body);
    }

    @Test
    public void analyzeWithEmailOrIpOnly() throws Exception {
        respond(200, Fixtures.load("analyze-fraud.json"));
        respond(200, Fixtures.load("analyze-fraud.json"));

        fraudProtection.analyze("someone@example.com", null);
        fraudProtection.analyze(null, "203.0.113.10");

        assertEquals("{\"email\":\"someone@example.com\"}", server.takeRequest().getBody().readUtf8());
        assertEquals("{\"userIp\":\"203.0.113.10\"}", server.takeRequest().getBody().readUtf8());
    }

    @Test
    public void requiresEmailOrUserIp() {
        IllegalArgumentException e =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> fraudProtection.analyze(new AnalyzeFraudRequest().firstName("Jane")));
        assertTrue(e.getMessage().contains("email or userIp"));
        assertThrows(IllegalArgumentException.class, () -> fraudProtection.analyze(" ", null));
        assertEquals(0, server.getRequestCount());
    }

    @Test
    public void requiresOriginWithOpportifyToken() {
        AnalyzeFraudRequest request =
                new AnalyzeFraudRequest().email("someone@example.com").opportifyToken("opptok_v1.x");
        assertThrows(IllegalArgumentException.class, () -> fraudProtection.analyze(request));
        assertEquals(0, server.getRequestCount());
    }

    @Test
    public void apiErrorsBecomeOpportifyException() {
        respond(
                429,
                "{\"errorCode\":\"TOO_MANY_REQUESTS\",\"errorMessage\":\"Rate limit exceeded.\"}");

        OpportifyException e =
                assertThrows(
                        OpportifyException.class,
                        () -> fraudProtection.analyze("someone@example.com", null));

        assertEquals(429, e.getStatusCode());
        assertEquals("TOO_MANY_REQUESTS", e.getErrorCode());
        assertEquals("Rate limit exceeded.", e.getMessage());
    }

    @Test
    public void responseThatDoesNotMatchTheSpecBecomesOpportifyException() {
        respond(200, "{\"score\":500}");

        OpportifyException e =
                assertThrows(
                        OpportifyException.class,
                        () -> fraudProtection.analyze("someone@example.com", null));

        assertEquals(OpportifyException.INVALID_RESPONSE, e.getErrorCode());
        assertFalse(e.getMessage().isEmpty());
    }
}
