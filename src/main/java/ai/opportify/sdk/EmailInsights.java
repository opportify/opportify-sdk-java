package ai.opportify.sdk;

import ai.opportify.client.ApiClient;
import ai.opportify.client.api.EmailInsightsApi;
import ai.opportify.client.model.AnalyzeEmail200Response;
import ai.opportify.client.model.AnalyzeEmailRequest;
import ai.opportify.client.model.BatchAnalyzeEmails202Response;
import ai.opportify.client.model.BatchAnalyzeEmailsRequest;
import ai.opportify.client.model.ExportCreatedResponse;
import ai.opportify.client.model.ExportRequest;
import ai.opportify.client.model.ExportStatusResponse;
import ai.opportify.client.model.GetEmailBatchStatus200Response;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Email Insights: analyze one email address, or a batch of them, and export batch results.
 *
 * <pre>{@code
 * EmailInsights emailInsights = new EmailInsights("YOUR-API-KEY");
 * AnalyzeEmail200Response result = emailInsights.analyze(
 *     new AnalyzeEmailRequest().email("someone@example.com").enableAI(true));
 * }</pre>
 *
 * <p>Every method throws {@link OpportifyException} (unchecked) when the call fails. In a
 * multithreaded application, create one instance per thread, and do not change its settings while
 * requests are in flight.
 */
public final class EmailInsights extends InsightsClient {

    private final EmailInsightsApi api;

    /**
     * Creates a client for the production API ({@code https://api.opportify.ai/insights/v1}).
     *
     * @param apiKey your Opportify API key
     * @throws IllegalArgumentException if {@code apiKey} is null or blank
     */
    public EmailInsights(String apiKey) {
        super(apiKey);
        this.api = new EmailInsightsApi(apiClient);
    }

    /**
     * Creates a client on top of an {@link ApiClient} you configured yourself (API key, base path,
     * HTTP client). The host, prefix and version setters still work and replace its base path.
     *
     * @param apiClient a configured generated client
     */
    public EmailInsights(ApiClient apiClient) {
        super(apiClient);
        this.api = new EmailInsightsApi(apiClient);
    }

    /**
     * Sets the API host. Default {@code https://api.opportify.ai}.
     *
     * @param host scheme and host, for example {@code https://api.opportify.ai}
     * @return this instance
     */
    public EmailInsights setHost(String host) {
        setHostValue(host);
        return this;
    }

    /**
     * Sets the path prefix. Default {@code insights}.
     *
     * @param prefix path prefix, may be empty
     * @return this instance
     */
    public EmailInsights setPrefix(String prefix) {
        setPrefixValue(prefix);
        return this;
    }

    /**
     * Sets the API version. Default {@code v1}.
     *
     * @param version API version, may be empty
     * @return this instance
     */
    public EmailInsights setVersion(String version) {
        setVersionValue(version);
        return this;
    }

    /**
     * Analyzes one email address with the API defaults.
     *
     * @param email the email address
     * @return the analysis
     * @throws OpportifyException if the call fails
     */
    public AnalyzeEmail200Response analyze(String email) {
        return analyze(new AnalyzeEmailRequest().email(requireText(email, "email")));
    }

    /**
     * Analyzes one email address.
     *
     * @param request the email and options ({@code enableAI}, {@code enableAutoCorrection},
     *     {@code enableDomainEnrichment})
     * @return the analysis
     * @throws OpportifyException if the call fails
     */
    public AnalyzeEmail200Response analyze(AnalyzeEmailRequest request) {
        requireNonNull(request, "request");
        return execute(() -> api.analyzeEmail(request));
    }

    /**
     * Starts a batch job from a list of email addresses.
     *
     * @param request the emails and options
     * @return the job, including its {@code jobId}
     * @throws OpportifyException if the call fails
     */
    public BatchAnalyzeEmails202Response batchAnalyze(BatchAnalyzeEmailsRequest request) {
        requireNonNull(request, "request");
        return execute(() -> api.batchAnalyzeEmails(request));
    }

    /**
     * Starts a batch job from plain text with one email address per line. The API turns on AI
     * analysis and auto-correction for plain-text batches.
     *
     * @param emailsOnePerLine the email addresses, one per line
     * @return the job, including its {@code jobId}
     * @throws OpportifyException if the call fails
     */
    public BatchAnalyzeEmails202Response batchAnalyzeText(String emailsOnePerLine) {
        requireText(emailsOnePerLine, "emailsOnePerLine");
        return post(
                "/email/batch",
                "text/plain",
                emailsOnePerLine,
                null,
                BatchAnalyzeEmails202Response.class);
    }

    /**
     * Starts a batch job from a CSV, TSV or XLSX file. The API finds the email column itself.
     *
     * @param file the file to upload
     * @param name optional job name, or {@code null}
     * @param enableAI optional, or {@code null} for the API default
     * @param enableAutoCorrection optional, or {@code null} for the API default
     * @return the job, including its {@code jobId}
     * @throws IllegalArgumentException if the file does not exist
     * @throws OpportifyException if the call fails
     */
    public BatchAnalyzeEmails202Response batchAnalyzeFile(
            File file, String name, Boolean enableAI, Boolean enableAutoCorrection) {
        Map<String, Object> form = new HashMap<>();
        form.put("file", requireFile(file));
        if (name != null) {
            form.put("name", name);
        }
        if (enableAI != null) {
            form.put("enableAI", enableAI.toString());
        }
        if (enableAutoCorrection != null) {
            form.put("enableAutoCorrection", enableAutoCorrection.toString());
        }
        return post(
                "/email/batch",
                "multipart/form-data",
                null,
                form,
                BatchAnalyzeEmails202Response.class);
    }

    /**
     * Starts a batch job from a CSV, TSV or XLSX file with the API defaults.
     *
     * @param file the file to upload
     * @return the job, including its {@code jobId}
     * @throws OpportifyException if the call fails
     */
    public BatchAnalyzeEmails202Response batchAnalyzeFile(File file) {
        return batchAnalyzeFile(file, null, null, null);
    }

    /**
     * Gets the status of a batch job, and its download links once it is done.
     *
     * @param jobId the job ID returned when the batch was submitted
     * @return the job status
     * @throws OpportifyException if the call fails
     */
    public GetEmailBatchStatus200Response getBatchStatus(String jobId) {
        String id = requireText(jobId, "jobId");
        return execute(() -> api.getEmailBatchStatus(id));
    }

    /**
     * Requests a custom export of a completed batch job.
     *
     * @param jobId the batch job ID
     * @param request export type, filters and columns, or {@code null} for the defaults
     * @return the export, including its {@code exportId}
     * @throws OpportifyException if the call fails
     */
    public ExportCreatedResponse createBatchExport(String jobId, ExportRequest request) {
        String id = requireText(jobId, "jobId");
        return execute(() -> api.createEmailBatchExport(id, request));
    }

    /**
     * Requests an export of a completed batch job with the default settings.
     *
     * @param jobId the batch job ID
     * @return the export, including its {@code exportId}
     * @throws OpportifyException if the call fails
     */
    public ExportCreatedResponse createBatchExport(String jobId) {
        return createBatchExport(jobId, null);
    }

    /**
     * Gets the status of an export, and its download URL once it is ready.
     *
     * @param jobId the batch job ID
     * @param exportId the export ID
     * @return the export status
     * @throws OpportifyException if the call fails
     */
    public ExportStatusResponse getBatchExportStatus(String jobId, String exportId) {
        String id = requireText(jobId, "jobId");
        String export = requireText(exportId, "exportId");
        return execute(() -> api.getEmailBatchExportStatus(id, export));
    }
}
