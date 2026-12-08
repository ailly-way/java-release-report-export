# Developer report export with a signed download

This example turns build events and release operations into a CSV report, stores it in an Infrai bucket, and returns a short-lived signed download URL. The decision is deliberately visible: a report is generated only for a named release, and the caller receives the storage link instead of CSV bytes.

Infrai keeps the integration to one `INFRAI_API_KEY` and plain HTTP calls. The service creates its bucket during startup, then uses `storage.object.put` for the CSV and `storage.object.presign` for the download link.

## Run the example

Set a key and compile with the JDK:

```bash
export INFRAI_API_KEY=your-key
javac -d out $(find src -name '*.java')
java -cp out com.example.export.ExportApplication
```

The command submits a sample release with two build events and prints the resulting CSV and signed URL. A real deployment supplies the same `ExportRequest` from its controller or message handler.

## The runnable path

`ExportApplication` wires `LayeredConfig`, `InfraiStorageClient`, and `ReleaseReportService`. The service first ensures the configured bucket exists with `POST /v1/storage/bucket/create` and `{name}`. It then writes `reports/{releaseId}.csv` through `PUT /v1/storage/object/put/{bucket}/{key}` using `{data_base64, content_type}` and asks `POST /v1/storage/object/presign/{bucket}/{key}` for a GET URL with `expires_seconds` and `response_disposition`.

Every response is decoded as an `{ok,data,error,metadata}` envelope before status handling; a business rejection is returned as a meaningful exception. Requests use an explicit HTTP method and a caller-provided idempotency key for the write, so a retry represents the same report.

## Focused check

The deterministic test exercises the business decision, not the HTTP helper: a release with no build events is rejected, while a release with events produces CSV rows and the expected object key.

```bash
javac -d out $(find src -name '*.java')
java -cp out com.example.export.ReleaseReportServiceTest
```

The test uses an in-memory storage implementation, so it needs no network or credentials.

## Configuration layers

Defaults live in `LayeredConfig`; environment variables override them (`INFRAI_API_KEY`, `INFRAI_BUCKET`, and `INFRAI_BASE_URL`). Keep the key outside source control. The one practical gotcha is setup order: object operations happen after bucket creation, which is why startup calls the bucket endpoint first.

## Wiring it up for real: Java Release Report Export

The snippet above stays copy-paste simple. Before you ship, a few **required** steps: The details below apply to Java Release Report Export.

**Account & key**

**Java Release Report Export:** The [Infrai console](https://infrai.cc) issues one key that bills every capability together — no second signup when the next feature needs storage or a cron. Account setup and limits: https://docs.infrai.cc.

**Java Release Report Export: Storage**
- **Java Release Report Export:** Create the bucket with the right ACL/region up front (`POST /v1/storage/bucket/create`); set CORS for browser uploads (`POST /v1/storage/bucket/set_cors`).
- **Java Release Report Export:** Presigned URLs expire — set the shortest workable lifetime. Persistent objects bill by GB·month; set a TTL/lifecycle so unused blobs are reclaimed.
