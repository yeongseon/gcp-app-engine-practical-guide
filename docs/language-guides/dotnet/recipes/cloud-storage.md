# .NET Recipe: Cloud Storage

Use Cloud Storage for durable files, reports, and user uploads instead of writing anything important to the Flexible instance filesystem.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Cloud Storage client]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `Google.Cloud.Storage.V1` | Cloud Storage client library |
| ASP.NET Core form/file abstractions | Accept uploads and stream content |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```csharp
StorageClient storage = await StorageClient.CreateAsync();
using var stream = file.OpenReadStream();
await storage.UploadObjectAsync(bucketName, objectName, file.ContentType, stream);
```

## Operational Checklist

- Validate file size and content type before upload.
- Use bucket IAM instead of embedding credentials in code.
- Store bucket names in configuration so environments stay separate.
- Return metadata or signed access patterns rather than keeping files on the instance.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Creating `Google.Cloud.Storage.V1.StorageClient` per request adds unnecessary auth and transport overhead instead of reusing a long-lived client through DI.
- Signed URL V4 generation fails when the service account lacks signing capability or the code assumes local key files instead of the deployed identity.
- Upload handlers that buffer `IFormFile` fully into memory can trigger large memory spikes or slow requests on App Engine instances.
- Object names and content types can drift from expectations when file metadata is not normalized before the upload call.

## Validation Steps

- Deploy a fresh `$VERSION_ID` and upload a small test file through the ASP.NET Core endpoint to confirm the object lands in the expected bucket and path.
- Generate a signed URL V4 from the deployed service and verify it downloads the object before expiration and fails after expiration.
- Upload a file large enough to exercise streaming and confirm the handler uses `IFormFile.OpenReadStream()` without buffering the entire payload in memory.
- Inspect logs for bucket name, object name, and request correlation so failed uploads can be traced without exposing file contents.


## Design Notes

- Register `StorageClient` as a singleton or shared service so uploads reuse the same authenticated transport stack.
- Keep bucket names, object prefixes, and signed URL expiration policies in configuration rather than scattering them across controllers.
- Stream user uploads directly from `IFormFile` into Cloud Storage and enforce size and content-type validation before the transfer starts.
- Treat signed URL generation as an explicit application boundary with documented TTL, object naming, and access assumptions.

## See Also

- [.NET Recipes Index](./index.md)
- [Cloud Logging Recipe](./cloud-logging.md)
- [Configuration](../03-configuration.md)
- [Platform: Security Model](../../../platform/security-model.md)
- [Best Practices: Reliability](../../../best-practices/reliability.md)

## Sources

- [Cloud Storage client libraries](https://cloud.google.com/storage/docs/reference/libraries)
