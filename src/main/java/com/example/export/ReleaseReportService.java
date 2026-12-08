package com.example.export;

import java.util.*;

public final class ReleaseReportService {
    private final InfraiStorageClient storage;
    public ReleaseReportService(InfraiStorageClient storage) { this.storage = storage; }
    public ExportResult export(ExportRequest request) throws Exception {
        if (request.releaseId().isBlank()) throw new IllegalArgumentException("releaseId is required");
        if (request.events().isEmpty()) throw new IllegalArgumentException("at least one build event is required");
        StringBuilder csv = new StringBuilder("release_id,event,status,diagnostic\n");
        for (BuildEvent event : request.events()) {
            csv.append(request.releaseId()).append(',').append(event.name()).append(',')
                    .append(event.status()).append(',').append(event.diagnostic()).append('\n');
        }
        String key = "reports/" + request.releaseId() + ".csv";
        storage.put(key, csv.toString(), "release-report-" + request.releaseId());
        return new ExportResult(key, csv.toString(), storage.presign(key));
    }
    public record ExportRequest(String releaseId, List<BuildEvent> events) {}
    public record BuildEvent(String name, String status, String diagnostic) {}
    public record ExportResult(String objectKey, String csv, String downloadUrl) {}
}
