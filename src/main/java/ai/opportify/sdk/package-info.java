/**
 * Simple entry points to the Opportify Insights API.
 *
 * <p>{@link ai.opportify.sdk.EmailInsights} and {@link ai.opportify.sdk.IpInsights} take an API
 * key, call the generated client in {@code ai.opportify.client}, and turn every failure into an
 * unchecked {@link ai.opportify.sdk.OpportifyException} that carries the HTTP status and the
 * API's {@code errorCode} and {@code errorMessage}. Request and response types are the generated
 * models in {@code ai.opportify.client.model}.
 */
package ai.opportify.sdk;
