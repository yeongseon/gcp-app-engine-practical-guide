# Version Management

App Engine versions are release artifacts. Good operations depend on knowing which version is serving traffic, which version is safe to roll back to, and which versions are only consuming quota and cost.

Version management is not only cleanup. It is a release-control discipline.

## Version Lifecycle

```mermaid
flowchart LR
    A[Build artifact] --> B[Deploy version]
    B --> C[Validate startup]
    C --> D[Receive no traffic or limited traffic]
    D --> E[Promote to stable]
    E --> F[Retain during confidence window]
    F --> G[Delete when no longer needed]
```

Each stage answers a different question:

- deployed: did the version start and register correctly?
- receiving limited traffic: does it behave correctly in production?
- promoted: should it become the stable target?
- retained: is fast rollback still needed?
- deleted: is it safe to remove release inventory?

## What a Version Represents

| Concept | Operational meaning |
|---|---|
| Service | A logical application component with its own routing |
| Version | A deployable release of that service |
| Serving status | Whether the version is currently able to receive traffic |
| Traffic allocation | Percentage or default routing assigned to the version |

## Deployment Commands You Will Use Often

Deploy a new version:

```bash
gcloud app deploy app.yaml \
    --project=$PROJECT_ID \
    --version=$VERSION_ID \
    --no-promote
```

List versions:

```bash
gcloud app versions list \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME
```

Delete an old version:

```bash
gcloud app versions delete $VERSION_ID \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME
```

## Serving Status and Promotion

```mermaid
flowchart TB
    A[Version exists] --> B{Serving?}
    B -->|Yes| C[Eligible for traffic]
    B -->|No| D[Retained for audit or disabled state]
    C --> E{Traffic assigned?}
    E -->|Yes| F[Active production role]
    E -->|No| G[Standby rollback candidate]
```

Key point: a deployed version does not need to receive traffic immediately. That separation is what enables safer rollout.

## Version Naming Strategy

Choose version IDs that answer “what is this?” without requiring incident-time archaeology.

Good patterns include:

- `v20260407-1200`
- `build-1842`
- `release-2026-04-07`

Avoid names like `test2`, `new`, or `final-final`.

## Retention Policy

| Version category | Keep? | Reason |
|---|---|---|
| Current stable | Yes | Active production traffic |
| Previous stable | Yes, at least through confidence window | Fast rollback target |
| Active canary | Yes | Ongoing rollout evaluation |
| Failed experiment | Usually no after analysis | Reduces clutter |
| Old unused versions | No | Avoids operational confusion and wasted resources |

Retention decisions should reflect:

- rollback window length
- compliance or audit needs
- quota and instance cost impact
- release frequency

## Promotion Workflow

1. Deploy with a clear `$VERSION_ID`.
2. Validate startup logs and health behavior.
3. Send limited traffic or keep the version dark if needed.
4. Promote only after metrics support the change.
5. Retain the old stable version until the confidence window closes.
6. Delete truly stale versions on a routine cadence.

## Deletion Considerations

Before deleting a version, confirm:

- it is not receiving traffic
- it is not the named rollback target
- no incident review still depends on keeping it live
- related dashboards and alerts do not assume its existence

Deleting versions too early slows incident response because rollback becomes a rebuild problem instead of a traffic problem.

## Routine Version Review

```mermaid
flowchart TD
    A[Weekly or release-cycle review] --> B[List versions by service]
    B --> C[Mark stable rollback stale]
    C --> D[Delete stale versions]
    D --> E[Record current stable and rollback target]
```

Useful operational questions:

- Which version is stable right now?
- Which version is the immediate rollback candidate?
- Are there versions still running that nobody can explain?
- Do version names line up with build records and change tickets?

## Common Mistakes

- promoting immediately on deploy with no observation window
- keeping too many ambiguous versions alive indefinitely
- deleting the previous stable version during the same release event
- using unreadable version IDs that slow incident response
- failing to compare canary and stable behavior by version-specific dashboards

!!! tip
    A version inventory should be boring to read. If operators cannot identify the stable and rollback versions in seconds, the naming and retention policy needs work.

## Quick Audit Checklist

- Every service has a clearly identified stable version.
- Every recent deployment has a readable version ID.
- Old versions are reviewed on a schedule.
- Deletion happens only after traffic and rollback checks.
- Dashboards can filter by service and version.

## See Also

- [Traffic Splitting](./traffic-splitting.md)
- [Monitoring](./monitoring.md)
- [Updates and Migration](./updates-and-migration.md)
- [Platform: Services and Versions](../platform/services-and-versions.md)
- [Best Practices: Deployment](../best-practices/deployment.md)

## Sources

- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [Deploying your app](https://cloud.google.com/appengine/docs/standard/testing-and-deploying-your-app)
- [App Engine services, versions, and instances](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
