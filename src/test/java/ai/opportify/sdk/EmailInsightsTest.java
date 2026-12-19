package ai.opportify.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.opportify.client.model.AnalyzeEmail200Response;
import ai.opportify.client.model.AnalyzeEmailRequest;
import ai.opportify.client.model.BatchAnalyzeEmails202Response;
import ai.opportify.client.model.BatchAnalyzeEmailsRequest;
import ai.opportify.client.model.ExportCreatedResponse;
import ai.opportify.client.model.ExportRequest;
import ai.opportify.client.model.ExportStatusResponse;
import ai.opportify.client.model.GetEmailBatchStatus200Response;
import java.io.File;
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

public class EmailInsightsTest {

    private MockWebServer server;
    private EmailInsights emailInsights;

    @BeforeEach
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        emailInsights =
                new EmailInsights("test-key").setHost(server.url("/").toString());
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
        assertEquals(
                "https://api.opportify.ai/insights/v1", new EmailInsights("k").getBasePath());
    }

    @Test
    public void buildsBasePathFromHostPrefixAndVersion() {
        EmailInsights client =
                new EmailInsights("k")
                        .setHost("https://example.test/")
                        .setPrefix("/custom/")
                        .setVersion("v2");
        assertEquals("https://example.test/custom/v2", client.getBasePath());
        assertEquals("https://example.test", client.setPrefix("").setVersion(null).getBasePath());
    }

    @Test
    public void rejectsBlankApiKey() {
        assertThrows(IllegalArgumentException.class, () -> new EmailInsights(" "));
    }

    @Test
    public void analyzeSendsJsonWithApiKeyHeader() throws Exception {
        respond(200, Fixtures.withUnknownField(Fixtures.load("analyze-email.json")));

        AnalyzeEmail200Response result =
                emailInsights.analyze(
                        new AnalyzeEmailRequest()
                                .email("someone@example.com")
                                .enableAI(true)
                                .enableAutoCorrection(false));

        assertEquals("some-email@domain.com", result.getEmailAddress());
        assertEquals(Integer.valueOf(850), result.getRiskReport().getScore());
        assertEquals(Boolean.TRUE, result.getEmailDNS().getMxRelay());
        assertEquals("security-gateway", result.getEmailDNS().getMxRelayCategory());
        // Fields the SDK does not know yet must not break parsing.
        assertTrue(result.getAdditionalProperties().containsKey("fieldAddedLater"));

        RecordedRequest request = server.takeRequest();
        assertEquals("POST", request.getMethod());
        assertEquals("/insights/v1/email/analyze", request.getPath());
        assertEquals("test-key", request.getHeader("x-opportify-token"));
        assertTrue(request.getHeader("Content-Type").startsWith("application/json"));
        String body = request.getBody().readUtf8();
        assertTrue(body.contains("\"email\":\"someone@example.com\""), body);
        assertTrue(body.contains("\"enableAI\":true"), body);
        assertTrue(body.contains("\"enableAutoCorrection\":false"), body);
    }

    @Test
    public void analyzeWithJustAnEmail() throws Exception {
        respond(200, Fixtures.load("analyze-email.json"));
        emailInsights.analyze("a@example.com");
        assertEquals("{\"email\":\"a@example.com\"}", server.takeRequest().getBody().readUtf8());
    }

    @Test
    public void apiErrorsBecomeOpportifyException() {
        respond(
                400,
                "{\"errorCode\":\"INVALID_EMAIL\",\"errorMessage\":\"The email is not valid.\"}");

        OpportifyException e =
                assertThrows(OpportifyException.class, () -> emailInsights.analyze("nope"));

        assertEquals(400, e.getStatusCode());
        assertEquals("INVALID_EMAIL", e.getErrorCode());
        assertEquals("The email is not valid.", e.getErrorMessage());
    }

    @Test
    public void batchAnalyzeSendsJson() throws Exception {
        respond(202, "{\"jobId\":\"job-1\",\"status\":\"QUEUED\"}");

        BatchAnalyzeEmails202Response job =
                emailInsights.batchAnalyze(
                        new BatchAnalyzeEmailsRequest()
                                .emails(Arrays.asList("a@example.com", "b@example.com"))
                                .name("list"));

        assertEquals("job-1", job.getJobId());
        RecordedRequest request = server.takeRequest();
        assertEquals("/insights/v1/email/batch", request.getPath());
        assertTrue(request.getHeader("Content-Type").startsWith("application/json"));
    }

    @Test
    public void batchAnalyzeTextSendsPlainText() throws Exception {
        respond(202, "{\"jobId\":\"job-2\",\"status\":\"QUEUED\"}");

        BatchAnalyzeEmails202Response job =
                emailInsights.batchAnalyzeText("a@example.com\nb@example.com");

        assertEquals("job-2", job.getJobId());
        RecordedRequest request = server.takeRequest();
        assertEquals("/insights/v1/email/batch", request.getPath());
        assertEquals("test-key", request.getHeader("x-opportify-token"));
        assertTrue(request.getHeader("Content-Type").startsWith("text/plain"));
        assertEquals("a@example.com\nb@example.com", request.getBody().readUtf8());
    }

    @Test
    public void batchAnalyzeFileSendsMultipart(@TempDir Path dir) throws Exception {
        Path csv = dir.resolve("emails.csv");
        Files.write(csv, "email\na@example.com\n".getBytes(StandardCharsets.UTF_8));
        respond(202, "{\"jobId\":\"job-3\",\"status\":\"QUEUED\"}");

        BatchAnalyzeEmails202Response job =
                emailInsights.batchAnalyzeFile(csv.toFile(), "my list", true, false);

        assertEquals("job-3", job.getJobId());
        RecordedRequest request = server.takeRequest();
        assertEquals("/insights/v1/email/batch", request.getPath());
        assertTrue(request.getHeader("Content-Type").startsWith("multipart/form-data"));
        String body = request.getBody().readUtf8();
        assertTrue(body.contains("name=\"file\"; filename=\"emails.csv\""), body);
        assertTrue(body.contains("a@example.com"), body);
        assertTrue(body.contains("name=\"name\""), body);
        assertTrue(body.contains("my list"), body);
        assertTrue(body.contains("name=\"enableAI\""), body);
        assertTrue(body.contains("name=\"enableAutoCorrection\""), body);
    }

    @Test
    public void batchAnalyzeFileRejectsMissingFile() {
        assertThrows(
                IllegalArgumentException.class,
                () -> emailInsights.batchAnalyzeFile(new File("does-not-exist.csv")));
        assertEquals(0, server.getRequestCount());
    }

    @Test
    public void batchStatusAndExports() throws Exception {
        respond(200, "{\"jobId\":\"job-1\",\"status\":\"COMPLETED\",\"progress\":100}");
        respond(202, "{\"jobId\":\"job-1\",\"exportId\":\"exp-1\",\"status\":\"QUEUED\"}");
        respond(200, Fixtures.load("export-status.json"));

        GetEmailBatchStatus200Response status = emailInsights.getBatchStatus("job-1");
        ExportCreatedResponse export =
                emailInsights.createBatchExport("job-1", new ExportRequest().exportType("csv"));
        ExportStatusResponse exportStatus = emailInsights.getBatchExportStatus("job-1", "exp-1");

        assertEquals("COMPLETED", status.getStatus());
        assertEquals("exp-1", export.getExportId());
        assertEquals(
                "https://downloads.example.com/exports/export.csv", exportStatus.getDownloadUrl());

        assertEquals("/insights/v1/email/batch/job-1", server.takeRequest().getPath());
        RecordedRequest create = server.takeRequest();
        assertEquals("POST", create.getMethod());
        assertEquals("/insights/v1/email/batch/job-1/exports", create.getPath());
        String createBody = create.getBody().readUtf8();
        assertEquals("{\"exportType\":\"csv\"}", createBody);
        assertEquals("/insights/v1/email/batch/job-1/exports/exp-1", server.takeRequest().getPath());
    }

    @Test
    public void createBatchExportWithoutOptions() throws Exception {
        respond(202, "{\"jobId\":\"job-1\",\"exportId\":\"exp-2\",\"status\":\"QUEUED\"}");
        assertEquals("exp-2", emailInsights.createBatchExport("job-1").getExportId());
        RecordedRequest request = server.takeRequest();
        assertEquals("POST", request.getMethod());
        assertEquals("/insights/v1/email/batch/job-1/exports", request.getPath());
    }

    @Test
    public void rejectsBlankIds() {
        assertThrows(IllegalArgumentException.class, () -> emailInsights.getBatchStatus(" "));
        assertThrows(
                IllegalArgumentException.class,
                () -> emailInsights.getBatchExportStatus("job-1", ""));
        assertEquals(0, server.getRequestCount());
    }
}
