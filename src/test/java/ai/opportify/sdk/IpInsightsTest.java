package ai.opportify.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.opportify.client.model.AnalyzeIp200Response;
import ai.opportify.client.model.AnalyzeIpRequest;
import ai.opportify.client.model.BatchAnalyzeIps202Response;
import ai.opportify.client.model.BatchAnalyzeIpsRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class IpInsightsTest {

    private static final String EXPECTED_IP = "192.168.0.1";

    private MockWebServer server;
    private IpInsights ipInsights;

    @BeforeEach
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        ipInsights = new IpInsights("test-key").setHost(server.url("/").toString());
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
    public void analyzeSendsJsonWithApiKeyHeader() throws Exception {
        respond(200, Fixtures.load("analyze-ip.json"));

        AnalyzeIp200Response result =
                ipInsights.analyze(new AnalyzeIpRequest().ip("203.0.113.10").enableAI(true));

        assertEquals(EXPECTED_IP, result.getIpAddress());
        RecordedRequest request = server.takeRequest();
        assertEquals("/insights/v1/ip/analyze", request.getPath());
        assertEquals("test-key", request.getHeader("x-opportify-token"));
        String body = request.getBody().readUtf8();
        assertTrue(body.contains("\"ip\":\"203.0.113.10\""), body);
        assertTrue(body.contains("\"enableAI\":true"), body);
    }

    @Test
    public void batchAnalyzeVariants(@TempDir Path dir) throws Exception {
        respond(202, "{\"jobId\":\"j1\",\"status\":\"QUEUED\"}");
        respond(202, "{\"jobId\":\"j2\",\"status\":\"QUEUED\"}");
        respond(202, "{\"jobId\":\"j3\",\"status\":\"QUEUED\"}");
        Path csv = dir.resolve("ips.csv");
        Files.write(csv, "ip\n203.0.113.10\n".getBytes(StandardCharsets.UTF_8));

        BatchAnalyzeIps202Response json =
                ipInsights.batchAnalyze(
                        new BatchAnalyzeIpsRequest()
                                .ips(Arrays.asList("203.0.113.10", "2001:db8::1")));
        BatchAnalyzeIps202Response text = ipInsights.batchAnalyzeText("203.0.113.10\n2001:db8::1");
        BatchAnalyzeIps202Response file = ipInsights.batchAnalyzeFile(csv.toFile(), null, false);

        assertEquals("j1", json.getJobId());
        assertEquals("j2", text.getJobId());
        assertEquals("j3", file.getJobId());

        assertTrue(server.takeRequest().getHeader("Content-Type").startsWith("application/json"));
        assertTrue(server.takeRequest().getHeader("Content-Type").startsWith("text/plain"));
        RecordedRequest multipart = server.takeRequest();
        assertEquals("/insights/v1/ip/batch", multipart.getPath());
        String body = multipart.getBody().readUtf8();
        assertTrue(body.contains("filename=\"ips.csv\""), body);
        assertTrue(body.contains("name=\"enableAI\""), body);
        assertFalse(body.contains("name=\"name\""), body);
    }

    @Test
    public void batchStatusAndExportPaths() throws Exception {
        respond(200, "{\"jobId\":\"j1\",\"status\":\"COMPLETED\"}");
        respond(202, "{\"jobId\":\"j1\",\"exportId\":\"e1\",\"status\":\"QUEUED\"}");
        respond(200, Fixtures.load("export-status.json"));

        ipInsights.getBatchStatus("j1");
        ipInsights.createBatchExport("j1");
        ipInsights.getBatchExportStatus("j1", "e1");

        assertEquals("/insights/v1/ip/batch/j1", server.takeRequest().getPath());
        assertEquals("/insights/v1/ip/batch/j1/exports", server.takeRequest().getPath());
        assertEquals("/insights/v1/ip/batch/j1/exports/e1", server.takeRequest().getPath());
    }

    @Test
    public void errorWithoutJsonBodyFallsBackToHttpStatus() {
        server.enqueue(new MockResponse().setResponseCode(502).setBody("Bad Gateway"));

        OpportifyException e =
                assertThrows(OpportifyException.class, () -> ipInsights.analyze("203.0.113.10"));

        assertEquals(502, e.getStatusCode());
        assertEquals("HTTP_502", e.getErrorCode());
        assertEquals("Bad Gateway", e.getMessage());
    }

    @Test
    public void responseThatDoesNotMatchTheSpecBecomesOpportifyException() {
        respond(200, "{\"ipAddress\":\"203.0.113.10\"}");

        OpportifyException e =
                assertThrows(OpportifyException.class, () -> ipInsights.analyze("203.0.113.10"));

        assertEquals(OpportifyException.INVALID_RESPONSE, e.getErrorCode());
        assertEquals(0, e.getStatusCode());
    }
}
