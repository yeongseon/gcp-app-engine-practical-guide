# Java Recipe: Cloud Storage

Cloud Storage is the default answer when a Java service needs durable object storage instead of temporary instance filesystem access.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Storage client]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `com.google.cloud:google-cloud-storage` | Cloud Storage client |
| Spring MVC multipart support | File upload handling |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```java
Storage storage = StorageOptions.getDefaultInstance().getService();
BlobId blobId = BlobId.of(bucketName, objectName);
BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setContentType(contentType).build();
storage.create(blobInfo, fileBytes);
```

## Operational Checklist

- Use bucket-level IAM or uniform bucket-level access consistently.
- Validate content type and size before upload.
- Store bucket names in configuration, not code.
- Return object metadata or signed URL patterns instead of treating the App Engine instance as a download origin.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Spring `Resource` abstractions that work for local files but fail in production when code assumes writable instance filesystem paths instead of Cloud Storage objects.
- Multipart upload limits that stay at Spring Boot defaults, causing larger files to fail before the Storage client ever runs.
- Signed URL generation that uses the wrong service account or omits required headers, producing links that fail only for browser downloads.
- Object metadata mismatches, such as missing content type or cache headers, that make uploads succeed but break downstream serving behavior.

## Validation Steps

1. Upload a file through the Spring MVC endpoint and confirm the multipart request stays within configured `spring.servlet.multipart` limits.
2. Retrieve the same object through the application and verify any `Resource`-based code reads from Cloud Storage rather than assuming local disk semantics.
3. Generate a signed URL from the deployed service and validate both success and expiration behavior from a browser or `curl`.
4. Inspect the uploaded object metadata and confirm content type, cache settings, and object name conventions match application expectations.


## Design Notes

- Isolate Cloud Storage access behind a Spring service so controllers are not coupled to blob naming, signed URL policy, or bucket selection logic.
- Prefer streaming upload and download paths over buffering whole files in memory when handling multipart requests in Spring Boot.
- Keep signed URL generation policy explicit: duration, HTTP method, and required headers should be application-level decisions.
- Document which paths use `Resource` abstractions and which use the Storage client directly so maintenance does not reintroduce local-filesystem assumptions.

## See Also

- [Java Recipes Index](./index.md)
- [Configuration](../03-configuration.md)
- [Cloud Logging Recipe](./cloud-logging.md)
- [Platform: Security Model](../../../platform/security-model.md)
- [Best Practices: Reliability](../../../best-practices/reliability.md)

## Sources

- [Cloud Storage client libraries](https://cloud.google.com/storage/docs/reference/libraries)
