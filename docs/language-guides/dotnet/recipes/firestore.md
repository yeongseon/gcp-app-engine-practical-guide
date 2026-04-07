# .NET Recipe: Firestore

Firestore is a strong fit for ASP.NET Core services that want a managed document store with flexible schema evolution and global operational simplicity.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Firestore document store]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `Google.Cloud.Firestore` | Firestore client library |
| repository or service abstraction | Hides document details from handlers |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```csharp
FirestoreDb db = await FirestoreDb.CreateAsync(projectId);
DocumentReference doc = db.Collection("orders").Document(orderId);
await doc.SetAsync(new { status = "created", createdAt = Timestamp.GetCurrentTimestamp() });
```

## Operational Checklist

- Choose document keys and collection layout deliberately.
- Use transactions only where consistency requires them.
- Keep latency-sensitive hot paths measured and visible in logs.
- Log document identifiers for failed writes, not full sensitive payloads.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Registering `FirestoreDb` repeatedly instead of as a singleton adds startup overhead and can scatter project or database configuration across services.
- Document reference bugs are easy to miss when collection and document path segments are composed dynamically and point to the wrong location.
- Transaction callbacks can run more than once on contention, which breaks handlers that perform external side effects inside the retryable block.
- POCO serialization mismatches can silently drop fields when property names, null handling, or timestamp types are not mapped deliberately.

## Validation Steps

- Deploy a fresh `$VERSION_ID` and confirm the service can create or fetch a known document through the registered Firestore client.
- Write and read back a document whose path is built from application inputs to verify collection and document reference composition is correct.
- Exercise one transaction under expected contention and confirm retry behavior does not duplicate side effects outside Firestore.
- Inspect logs for document IDs and collection names so failed reads or writes are traceable without emitting sensitive document bodies.


## Design Notes

- Register `FirestoreDb` once in DI and inject repositories or services that own collection naming and document mapping.
- Centralize document path construction so route handlers do not hand-build collection and document references inconsistently.
- Keep transaction delegates pure and retry-safe by moving network calls, email sends, and other side effects outside the Firestore retry loop.
- Define serialization rules for timestamps, enums, and optional fields explicitly so schema evolution stays predictable.

## See Also

- [.NET Recipes Index](./index.md)
- [Cloud Logging Recipe](./cloud-logging.md)
- [Configuration](../03-configuration.md)
- [Platform: Security Model](../../../platform/security-model.md)
- [Best Practices: Reliability](../../../best-practices/reliability.md)

## Sources

- [Firestore client libraries](https://cloud.google.com/firestore/docs/client/libraries)
