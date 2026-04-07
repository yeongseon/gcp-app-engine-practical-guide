# Updates and Migration

App Engine operations are not only about keeping current services stable. They also include moving to supported runtimes, adopting newer environment capabilities, and retiring legacy patterns before they turn into urgent platform work.

The safest update strategy separates runtime upgrades, environment migration, and application refactoring into observable phases.

## Update and Migration Landscape

```mermaid
flowchart TB
    A[Platform evolution] --> B[Runtime version updates]
    A --> C[Standard to Flexible migration]
    A --> D[Flexible to Standard reconsideration]
    A --> E[Python 2 to Python 3 migration]
```

## Runtime Updates

Runtime updates are normal platform maintenance, not exceptional events.

Examples include:

- moving from older supported language versions to newer supported ones
- updating framework dependencies so the new runtime remains compatible
- adjusting startup commands, dependency files, or build settings

Operational approach:

1. build and test on the target runtime locally or in CI
2. deploy a new App Engine version with the updated runtime
3. compare startup logs, latency, and dependency behavior against the current stable version
4. promote gradually using traffic splitting

## Standard to Flexible Migration

Standard-to-Flexible migration is usually driven by capability gaps such as custom runtime needs, native dependencies, background behavior, or broader operating-system control.

```mermaid
flowchart LR
    A[Current Standard service] --> B[Identify unmet capability]
    B --> C[Build Flexible-compatible version]
    C --> D[Deploy in parallel]
    D --> E[Compare behavior and cost]
    E --> F[Gradual traffic migration]
```

Evaluate before migrating:

- do you truly need custom runtime behavior?
- how will startup and scaling change?
- what is the new cost shape?
- will network integration or health-check semantics differ?

## Python 2 to Python 3 Migration

Python 2 migration deserves explicit mention because it usually includes both runtime and application changes.

Review:

- dependency compatibility
- Unicode and bytes behavior
- WSGI startup changes
- framework support levels
- handler and library assumptions that were tolerated in older runtimes

Do not treat Python 2 to Python 3 as a pure configuration change.

## Parallel Validation Strategy

| Phase | Goal |
|---|---|
| Build parity | Ensure the app starts and passes tests on the target runtime |
| Deploy parity | Ensure the new version deploys and serves health requests |
| Behavioral parity | Compare logs, traces, and responses against the current service |
| Traffic migration | Increase traffic gradually |
| Retirement | Remove the legacy version only after the confidence window |

## Migration Questions to Answer Early

- What capability is missing in the current environment?
- Which configuration files must change: `app.yaml`, Dockerfile, dependencies, build config?
- How will monitoring and alerts distinguish legacy from target version during the move?
- Which rollback path exists if the target environment behaves differently under real traffic?

## Common Migration Risks

- startup command or port binding differences
- dependency build failures on the new runtime
- changed concurrency or scaling behavior
- file system assumptions that do not hold in the new environment
- higher-than-expected cost after Flexible adoption

## Recommended Execution Pattern

```mermaid
flowchart TD
    A[Prepare code and config changes] --> B[Deploy target version]
    B --> C[Run smoke tests]
    C --> D[Send limited traffic]
    D --> E[Compare metrics logs traces cost]
    E --> F{Healthy and acceptable?}
    F -->|Yes| G[Increase traffic]
    F -->|No| H[Roll back and revise]
```

## Common Mistakes

- combining runtime migration, architecture change, and dependency overhaul into one opaque release
- failing to compare cost before committing to Flexible environment
- assuming local startup parity guarantees production parity
- deleting the stable rollback version too soon
- treating Python 2 to Python 3 as a syntax-only upgrade

!!! tip
    Migrations go best when you can compare old and new under the same service boundary with clear version-level observability. If you cannot compare, you are migrating blind.

## Migration Checklist

- Target runtime or environment choice is justified.
- Build and startup behavior are validated before promotion.
- Monitoring compares legacy and target versions.
- Cost and scaling changes are reviewed explicitly.
- Rollback remains available until the new version is proven stable.

## See Also

- [Traffic Splitting](./traffic-splitting.md)
- [Version Management](./version-management.md)
- [Cost Optimization](./cost-optimization.md)
- [Platform: Standard vs Flexible](../platform/standard-vs-flexible.md)
- [Environment Management](./environment-management.md)

## Sources

- [App Engine migration center](https://cloud.google.com/appengine/migration-center)
- [Runtime support schedule](https://cloud.google.com/appengine/docs/standard/lifecycle/support-schedule)
- [App Engine Flexible environment overview](https://cloud.google.com/appengine/docs/flexible)
- [Python 3 runtime for App Engine Standard](https://cloud.google.com/appengine/docs/standard/python3)
