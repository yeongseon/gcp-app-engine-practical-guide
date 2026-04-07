# Recipe: Use Firestore from a Python App Engine Service

Firestore fits document-oriented application data and is also the modern path for Datastore-mode style storage patterns.
It works well when your schema benefits from document modeling and managed indexing.

## When This Recipe Fits

Use Firestore when you need:

- document-oriented application records
- managed indexing without relational schema migration work
- application data patterns that align with entity or document retrieval

## Architecture

```mermaid
flowchart LR
A[Flask app] --> B[Firestore client]
B --> C[Firestore database]
```

## Python Example

```python
from google.cloud import firestore

db = firestore.Client()


def create_profile(user_id: str) -> None:
    db.collection("profiles").document(user_id).set({"status": "active"})
```

## Data-Model Guidance

Firestore design starts with query patterns.
Think about document shapes, collection layout, and index requirements before you scale usage.

## Design Guidance

- design documents around query patterns, not just object structure
- know whether you are using Firestore native mode or Datastore mode
- keep indexes and consistency expectations explicit in operations docs

## Validation Checklist

- the database mode is the one your application expects
- service identity has the correct permissions
- indexes required by the application are known and documented
- logs include entity or request identifiers during write failures

## Typical Patterns

| Pattern | Example |
|---|---|
| user profile store | one document per user |
| app settings | small configuration documents |
| event metadata | lightweight document records keyed by business identifier |

## Verification

```bash
gcloud firestore databases list --project=$PROJECT_ID
```

## Common Failure Modes

- assuming relational query patterns map directly into documents
- discovering required indexes only after production traffic arrives
- confusing Firestore native mode and Datastore mode assumptions

## Operational Tip

Document collection names, key conventions, and index expectations in the service README or runbook.
That makes incident response faster when query behavior changes.


## Failure Modes to Watch

- Required composite indexes are discovered only after deployment when a new query path returns an index-needed error.
- High-contention transactions repeatedly abort because multiple requests update the same documents concurrently.
- Batch writes exceed Firestore operation limits or document-size assumptions during import or fan-out workflows.
- Query design assumes relational joins or filtering patterns that Firestore cannot support efficiently.

## Validation Steps

1. Run each production query shape in staging and confirm no request requires an unexpected composite index.
2. Execute one transaction path under concurrent load to see whether contention retries stay within acceptable limits.
3. Test the largest expected batch write or import unit and confirm it remains inside Firestore batch and document limits.
4. Review logs for document IDs, collection names, and retry behavior so write failures are diagnosable without exposing sensitive data.


## Design Notes

- Design collections, document keys, and indexes from query patterns first because Firestore rewards intentional access design.
- Keep transaction scope narrow and retry-safe so high-contention documents do not become an availability bottleneck.
- Document index requirements, batch-size boundaries, and mode assumptions alongside the application code.
- Log business identifiers and retry outcomes so index and contention issues are visible during rollout.

## See Also

- [Cloud Storage](./cloud-storage.md)
- [Logging and Monitoring](../04-logging-monitoring.md)
- [Storage options](../../../platform/resource-relationships.md)

## Sources

- [Store and retrieve data](https://cloud.google.com/appengine/docs/standard/python3/building-app/storing-and-retrieving-data)
- [Use Cloud Firestore in Datastore mode](https://cloud.google.com/appengine/docs/standard/using-firestore-in-datastore-mode)
- [Firestore documentation](https://cloud.google.com/firestore/docs)
