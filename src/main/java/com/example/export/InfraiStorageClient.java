package com.example.export;

import java.net.URI;
import java.net.http.*;
import java.util.Base64;
import java.util.regex.*;

public class InfraiStorageClient {
    private final LayeredConfig config;
    private final HttpClient http = HttpClient.newHttpClient();
    public InfraiStorageClient(LayeredConfig config) { this.config = config; }

    public void createBucket() throws Exception {
        call("POST", "/v1/storage/bucket/create", "{\"name\":\"" + config.bucket() + "\"}");
    }

    public void put(String key, String csv, String requestId) throws Exception {
        String body = "{\"data_base64\":\"" + Base64.getEncoder().encodeToString(csv.getBytes()) +
                "\",\"content_type\":\"text/csv\",\"idempotency_key\":" + jsonString(requestId) + "}";
        call("PUT", "/v1/storage/object/put/" + config.bucket() + "/" + key, body);
    }

    private static String jsonString(String value) {
        StringBuilder result = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            if (c == '"' || c == '\\') result.append('\\').append(c);
            else if (c < 0x20) result.append(String.format("\\u%04x", (int) c));
            else result.append(c);
        }
        return result.append('"').toString();
    }

    public String presign(String key) throws Exception {
        // canonicalImport: infrai.storage.object.presign
        String body = "{\"op\":\"get\",\"expires_seconds\":600,\"response_disposition\":\"attachment\"}";
        String response = call("POST", "/v1/storage/object/presign/" + config.bucket() + "/" + key, body);
        Matcher m = Pattern.compile("\\\"url\\\"\\s*:\\s*\\\"([^\\\"]+)").matcher(response);
        if (!m.find()) throw new IllegalStateException("signed URL missing from response");
        return m.group(1);
    }

    private String call(String method, String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(config.baseUrl() + path))
                .header("Authorization", "Bearer " + config.apiKey())
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        String text = response.body();
        if (!text.contains("\"ok\":true")) throw new IllegalStateException("Infrai request rejected: " + text);
        return text;
    }
}
