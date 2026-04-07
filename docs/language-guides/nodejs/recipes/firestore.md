# Recipe: Firestore

Use this recipe to store and query document data from an Express service.

## Architecture

```mermaid
flowchart LR
A[Express app] --> B[Firestore client]
B --> C[Firestore database]
```

## Express Example

```javascript
import express from 'express';
import { Firestore } from '@google-cloud/firestore';

const app = express();
const db = new Firestore();

app.post('/notes', express.json(), async (req, res, next) => {
try {
const ref = await db.collection('notes').add({
title: req.body.title,
createdAt: new Date().toISOString()
});
res.status(201).json({ id: ref.id });
} catch (error) {
next(error);
}
});
```

## Why It Fits App Engine

Firestore aligns well with stateless App Engine services because the SDK uses managed remote storage rather than local state.

## Good Firestore Workloads

- user profile documents
- small business objects with flexible schemas
- metadata catalogs and application state records

## Validation Checklist

- the service account can read and write the target collection
- document IDs and indexes match query patterns
- request handlers fail cleanly when Firestore is unavailable

## Operational Notes

- design collections for query patterns you already know
- avoid excessive document fan-out from one request path
- log the document ID for create and update paths

Prefer additive schema evolution so existing documents do not break when the application version changes.

Plan indexes deliberately once query volume and access patterns become clear.

Review write amplification if one request updates many documents.

Capture the dominant read paths before optimizing indexes.

Avoid oversized documents when only small fields change frequently.

!!! tip
    Start with narrow collection names and explicit document shapes.
    It makes later indexing and query review easier.


## Failure Modes to Watch

- Composite queries failing after rollout because the required Firestore index still needs to be created and finished building.
- Transactions that read and write hot documents retrying repeatedly under contention, which can look like random latency in Express handlers.
- Batch writes growing past Firestore commit limits when one request tries to mutate too many documents at once.
- Document shape drifting between versions so later queries or security assumptions rely on fields older documents never had.

## Validation Steps

- Run the exact deployed query patterns, especially compound filters and ordered queries, and confirm no index creation links appear in errors.
- Exercise one transaction path under light contention so you can observe retry behavior and ensure the handler remains idempotent.
- Create a batch write near your expected maximum size and confirm the code splits work before Firestore limits are exceeded.
- Review logs for document IDs, collection names, and retry signals so you can distinguish index lag from application defects.


## Design Notes

- Design collection structure and indexes from known query patterns rather than letting route code invent ad hoc filters later.
- Keep Firestore transactions narrow and retry-safe because optimistic concurrency is normal, not exceptional.
- Split large write sets intentionally so one Node.js request never depends on an oversized batch commit.
- Treat document schema evolution as an application compatibility concern and log enough metadata to debug mixed-version data.

## See Also

- [Cloud Storage](./cloud-storage.md)
- [Pub/Sub](./pub-sub.md)
- [04 Logging and Monitoring](../04-logging-monitoring.md)

## Sources

- [Using Firestore](https://cloud.google.com/firestore/docs)
- [App Engine and Firestore](https://cloud.google.com/appengine/docs/standard/using-firestore)
