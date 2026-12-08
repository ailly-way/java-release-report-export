package com.example.export;

import java.util.List;
import static com.example.export.ReleaseReportService.*;

public final class ExportApplication {
    public static void main(String[] args) throws Exception {
        LayeredConfig config = LayeredConfig.fromEnvironment();
        InfraiStorageClient client = new InfraiStorageClient(config);
        client.createBucket();
        ReleaseReportService service = new ReleaseReportService(client);
        ExportResult result = service.export(new ExportRequest("release-2026-09", List.of(
                new BuildEvent("compile", "passed", "12 modules"),
                new BuildEvent("test", "passed", "48 checks"))));
        System.out.println(result.csv());
        System.out.println("Download: " + result.downloadUrl());
    }
}
