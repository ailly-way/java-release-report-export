package com.example.export;

public record LayeredConfig(String apiKey, String baseUrl, String bucket) {
    public static LayeredConfig fromEnvironment() {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        return new LayeredConfig(
                key,
                envOr("INFRAI_BASE_URL", "https://api.infrai.cc"),
                envOr("INFRAI_BUCKET", "developer-reports"));
    }
    private static String envOr(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
