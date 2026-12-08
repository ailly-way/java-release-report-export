package com.example.export;

import java.util.*;
import static com.example.export.ReleaseReportService.*;

public final class ReleaseReportServiceTest {
    public static void main(String[] args) throws Exception {
        FakeStorage fake = new FakeStorage();
        ReleaseReportService service = new ReleaseReportService(fake);
        ExportResult result = service.export(new ExportRequest("r1", List.of(new BuildEvent("build", "passed", "ok"))));
        assert result.objectKey().equals("reports/r1.csv");
        assert result.csv().contains("r1,build,passed,ok");
        try { service.export(new ExportRequest("r2", List.of())); throw new AssertionError(); }
        catch (IllegalArgumentException expected) { }
        System.out.println("ReleaseReportServiceTest passed");
    }
    static final class FakeStorage extends InfraiStorageClient {
        FakeStorage() { super(new LayeredConfig("test", "http://localhost", "test")); }
        public void put(String k, String c, String id) { }
        public String presign(String k) { return "https://download.test/" + k; }
    }
}
