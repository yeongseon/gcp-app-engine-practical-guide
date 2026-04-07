# Recipe: Cloud Storage

Use this recipe to store uploaded files or generated artifacts outside the App Engine instance filesystem.

## Architecture

```mermaid
flowchart LR
A[Browser upload] --> B[Express route]
B --> C[Cloud Storage bucket]
```

## Express Example

```javascript
import express from 'express';
import { Storage } from '@google-cloud/storage';

const app = express();
const storage = new Storage();
const bucket = storage.bucket(process.env.BUCKET_NAME);

app.post('/upload-text', express.text({ type: '*/*' }), async (req, res, next) => {
try {
const objectName = `notes/${Date.now()}.txt`;
await bucket.file(objectName).save(req.body, {
contentType: 'text/plain'
});
res.status(201).json({ objectName });
} catch (error) {
next(error);
}
});
```

## Why This Pattern Fits App Engine

App Engine instances are ephemeral, so durable files should live in Cloud Storage instead of local disk.

## Minimal Config

```yaml
env_variables:
  BUCKET_NAME: my-app-bucket
```

## Validation Steps

```bash
gcloud app deploy --project=$PROJECT_ID --version=$VERSION_ID
gcloud storage ls gs://$PROJECT_ID
```

After deployment, confirm that:

- the App Engine service account can write objects to the bucket
- object names are generated predictably
- uploaded content type is set intentionally

## Common Uses

- user uploads
- generated reports
- exported logs or audit artifacts
- public or signed-URL asset delivery

!!! tip
    Use Cloud Storage for durable files and keep the App Engine filesystem disposable.
    That reduces instance-coupled behavior and makes rollouts safer.


## Failure Modes to Watch

- Large uploads buffered fully in Express memory instead of streamed to Cloud Storage, which can inflate latency and trigger instance memory pressure.
- Signed URLs expiring sooner than the browser workflow expects, especially when upload forms or download links remain open for a long time.
- Browser uploads succeeding in local tests but failing in production because bucket CORS headers do not allow the real origin, method, or response headers.
- Object metadata such as `contentType` or cache settings being omitted, which makes downstream downloads or CDN behavior inconsistent.

## Validation Steps

- Upload a small file through the Express route and confirm the object appears in the expected bucket path with the intended `contentType`.
- Exercise one streaming or multipart upload path and one buffer-based upload path so memory usage and object integrity are both visible.
- Generate a signed URL, use it before expiry, then retry after expiry to confirm clients see the expected access failure.
- From the real browser origin, verify CORS preflight and final upload or download responses include the headers your frontend actually needs.


## Design Notes

- Prefer streaming uploads for larger payloads and reserve in-memory buffering for small objects you can bound confidently.
- Centralize bucket name, object prefix, and signed URL lifetime settings so routes do not invent their own storage conventions.
- Treat bucket CORS policy and object metadata as part of the application contract, not as separate infrastructure trivia.
- Keep object names deterministic enough for operators to trace one request to one stored artifact in logs.

## See Also

- [03 Configuration](../03-configuration.md)
- [Custom Domain](./custom-domain.md)
- [Docker Flexible](./docker-flexible.md)

## Sources

- [Using Cloud Storage with App Engine](https://cloud.google.com/appengine/docs/standard/using-cloud-storage)
- [Cloud Storage documentation](https://cloud.google.com/storage/docs)
