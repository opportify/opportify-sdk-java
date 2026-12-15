package ai.opportify.sdk;

import java.io.File;

/** Helpers shared by the product classes. Not part of the public API. */
final class ClientSupport {

    static final String DEFAULT_HOST = "https://api.opportify.ai";
    static final String DEFAULT_VERSION = "v1";
    static final String AUTH_NAME = "opportifyToken";

    private ClientSupport() {}

    /** Joins host, prefix and version, ignoring empty parts and extra slashes. */
    static String basePath(String host, String prefix, String version) {
        StringBuilder url = new StringBuilder(stripSlashes(host, true));
        for (String segment : new String[] {prefix, version}) {
            String clean = stripSlashes(segment == null ? "" : segment, false);
            if (!clean.isEmpty()) {
                url.append('/').append(clean);
            }
        }
        return url.toString();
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

    static <T> T requireNonNull(T value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " must not be null");
        }
        return value;
    }

    static File requireFile(File file) {
        if (file == null || !file.isFile()) {
            throw new IllegalArgumentException("file must be an existing file: " + file);
        }
        return file;
    }

    static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
