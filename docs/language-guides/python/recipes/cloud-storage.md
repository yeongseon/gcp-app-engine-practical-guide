# Recipe: Use Cloud Storage from a Python App Engine Service

Use Cloud Storage for durable object storage such as uploads, generated files, and static exports.
This is the standard replacement for any attempt to use App Engine local disk as persistent storage.

## When This Recipe Fits

Choose Cloud Storage when you need:

- persistent user uploads
- generated reports or exports
- shared file access across instances and versions
- static objects that do not belong in the application bundle

## Architecture

```mermaid
flowchart LR
A[Flask upload handler] --> B[Cloud Storage client library]
B --> C[Bucket]
```

## Python Example

```python
from google.cloud import storage

client = storage.Client()
bucket = client.bucket("$PROJECT_ID-uploads")


def upload_bytes(name: str, payload: bytes) -> None:
    blob = bucket.blob(name)
    blob.upload_from_string(payload)
```

## Deployment Notes

App Engine instances are ephemeral and only `/tmp` is writable.
That makes Cloud Storage the correct destination for any file that must survive instance restarts or be shared across instances.

## Design Guidance

- keep bucket names outside code when you promote across environments
- use service-account IAM instead of embedded keys
- separate public asset buckets from private application data buckets

## Typical Patterns

| Pattern | Example |
|---|---|
| uploads | user-submitted profile images |
| generated assets | nightly CSV exports |
| shared artifacts | documents referenced by multiple app instances |

## Validation Checklist

- bucket exists in the intended project
- service account has the correct storage permissions
- uploaded objects appear with the expected names and metadata
- application logs do not contain permission-denied errors

## Verification

```bash
gcloud storage buckets list --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app"' --project=$PROJECT_ID --limit=20
```

## Common Failure Modes

- attempting to persist files on local disk instead of Cloud Storage
- over-broad IAM that mixes public and private object access
- hard-coded bucket names that do not match environment promotion strategy


## Failure Modes to Watch

- Signed URL generation uses the wrong service account, expiration window, or hostname, so clients receive unusable upload links.
- Bucket-level IAM or uniform bucket access blocks writes that worked previously with object ACL assumptions.
- Browser uploads fail because the bucket CORS policy does not allow the production origin, method, or headers.
- Large file uploads exceed request, timeout, or resumable-upload expectations because the app tries to proxy bytes inline.

## Validation Steps

1. Upload a small object through the normal app flow and verify the object name, metadata, and bucket location are correct.
2. Generate a signed URL or public-access path, then test both the expected success case and an expired or unauthorized access case.
3. Perform a browser-based upload from the intended frontend origin to confirm bucket CORS settings allow the real request shape.
4. Test one larger file path to confirm the design uses direct or resumable uploads instead of forcing long proxy uploads through App Engine.


## Design Notes

- Separate private data buckets, public asset buckets, and upload staging buckets so IAM and retention policies stay simple.
- Decide early whether clients upload directly with signed URLs or through the app, because the failure modes differ significantly.
- Treat object naming, metadata, and lifecycle rules as part of the storage contract rather than incidental implementation detail.
- Log bucket, object key, and correlation identifiers without exposing sensitive object contents or signed URL secrets.

## See Also

- [Secret Manager](./secret-manager.md)
- [Configuration](../03-configuration.md)
- [Python Runtime](../python-runtime.md)

## Sources

- [Use Cloud Storage](https://cloud.google.com/appengine/docs/standard/using-cloud-storage)
- [Cloud Storage documentation](https://cloud.google.com/storage/docs)
