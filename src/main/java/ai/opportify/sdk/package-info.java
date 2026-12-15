/**
 * Simple entry points to the Opportify APIs.
 *
 * <p>{@link ai.opportify.sdk.EmailInsights} and {@link ai.opportify.sdk.IpInsights} call the
 * Insights API through the generated client in {@code ai.opportify.client}; {@link
 * ai.opportify.sdk.FraudProtection} calls the Fraud Protection API through the generated client in
 * {@code ai.opportify.client.fraud}. Each takes an API key and turns every failure into an
 * unchecked {@link ai.opportify.sdk.OpportifyException} that carries the HTTP status and the API's
 * {@code errorCode} and {@code errorMessage}. Request and response types are the generated models.
 */
package ai.opportify.sdk;
