# Java Recipe: Firestore

Firestore fits Java services that want a document model, flexible schema evolution, and managed scaling without operating a relational database tier.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Firestore client]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `com.google.cloud:google-cloud-firestore` | Firestore access |
| Domain mapper or repository layer | Isolates application code from Firestore details |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```java
Firestore firestore = FirestoreOptions.getDefaultInstance().getService();
DocumentReference doc = firestore.collection("orders").document(orderId);
doc.set(Map.of("status", "created", "createdAt", Instant.now().toString()));
```

## Operational Checklist

- Model document keys intentionally; ad hoc IDs make operational queries harder.
- Keep request latency in mind for hot read paths.
- Use transactions only where consistency actually requires them.
- Log collection and document identifiers for failed writes.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Spring Data Firestore entity mappings that miss collection, field, or ID annotations, leading to silent document shape drift.
- Mixing reactive request flows with blocking Firestore client calls, which can pin servlet or reactor threads under load.
- Queries that work in development but fail in production because required composite indexes were not created or exported in index YAML.
- Timestamp and nested-object serialization differences that make repository reads succeed but break downstream business logic.

## Validation Steps

1. Save and read back a representative document through the Spring repository or mapper layer to confirm annotation-driven field names match expectations.
2. Execute one query path that requires ordering or multiple filters and verify the needed composite index already exists in deployed configuration.
3. Load-test one hot path to confirm blocking Firestore calls are not accidentally running on reactive or request threads that must stay responsive.
4. Inspect logs for document IDs, collection names, and query failures so missing-index errors are easy to diagnose after deployment.


## Design Notes

- Keep Firestore document mapping explicit in entity classes or adapters so schema evolution is visible during code review.
- Choose blocking or reactive access deliberately; do not mix them casually in the same service boundary.
- Version and review composite index definitions alongside application code so new query shapes are deployable, not tribal knowledge.
- Design collection structure around access patterns first, because denormalized document models are expensive to correct later.

## See Also

- [Java Recipes Index](./index.md)
- [Cloud Logging Recipe](./cloud-logging.md)
- [Configuration](../03-configuration.md)
- [Platform: Security Model](../../../platform/security-model.md)
- [Best Practices: Reliability](../../../best-practices/reliability.md)

## Sources

- [Firestore client libraries](https://cloud.google.com/firestore/docs/client/libraries)
