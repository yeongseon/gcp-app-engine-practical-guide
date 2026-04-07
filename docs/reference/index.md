# Reference

This section is the quick-lookup companion to the conceptual and operational material in the guide.

Use it when you need commands, limits, runtime variables, logging query patterns, or a compact diagnostic workflow without reading a full tutorial.

## What This Section Covers

```mermaid
flowchart TB
    A[Reference] --> B[gcloud CLI Cheatsheet]
    A --> C[Service Limits]
    A --> D[Environment Variables]
    A --> E[Troubleshooting Quick Reference]
    A --> F[Cloud Logging Queries]
    A --> G[App Engine Diagnostics]
```

| Page | Use it for |
|---|---|
| [gcloud CLI Cheatsheet](./gcloud-cli-cheatsheet.md) | Daily App Engine command recall |
| [Service Limits](./service-limits.md) | Quotas, practical ceilings, and design guardrails |
| [Environment Variables](./environment-variables.md) | Built-in App Engine runtime variables |
| [Troubleshooting](./troubleshooting.md) | Quick symptom-to-action lookup |
| [Cloud Logging Queries](./cloud-logging-queries.md) | Reusable query patterns for production analysis |
| [App Engine Diagnostics](./app-engine-diagnostics.md) | Tools and checks for runtime, config, and release debugging |

## How to Use This Section

```mermaid
flowchart LR
    A[Question] --> B{What do you need?}
    B -->|Command| C[CLI Cheatsheet]
    B -->|Limit or quota| D[Service Limits]
    B -->|Runtime context| E[Environment Variables]
    B -->|Symptom triage| F[Troubleshooting]
    B -->|Log investigation| G[Cloud Logging Queries]
    B -->|Deep debug| H[Diagnostics]
```

## Typical Use Cases

- recall the exact `gcloud app versions` or traffic command syntax
- verify whether a failure could be caused by a quota or environment limit
- remember which built-in variable carries service or version identity
- jump from a symptom to the fastest relevant checks
- copy a known-good Cloud Logging query and adapt it by service or version

## Fast Reference Workflow

| If you know | Start here | Then move to |
|---|---|---|
| The command you need | [gcloud CLI Cheatsheet](./gcloud-cli-cheatsheet.md) | [App Engine Diagnostics](./app-engine-diagnostics.md) |
| The symptom but not the cause | [Troubleshooting](./troubleshooting.md) | [Cloud Logging Queries](./cloud-logging-queries.md) |
| The deployment changed recently | [App Engine Diagnostics](./app-engine-diagnostics.md) | [Operations: Version Management](../operations/version-management.md) |
| Logging is too noisy | [Cloud Logging Queries](./cloud-logging-queries.md) | [Operations: Monitoring](../operations/monitoring.md) |
| A config value is unclear | [Environment Variables](./environment-variables.md) | [Operations: Environment Management](../operations/environment-management.md) |

## What Good Reference Usage Looks Like

```mermaid
flowchart TD
    A[Start with concrete symptom or task] --> B[Use smallest relevant reference page]
    B --> C[Scope by service and version]
    C --> D[Collect evidence]
    D --> E[Escalate into operations page if decision is needed]
```

Reference content is most effective when it complements, rather than replaces, structured operational thinking.

For example:

- use the cheatsheet to execute the right command quickly
- use the logging query reference to narrow evidence
- use the operations pages when you must decide whether to roll back, tune scaling, or change security posture

## Reference Discipline

1. Always scope investigation by service first.
2. Add version scope as soon as a release is involved.
3. Prefer built-in variables and official commands over local conventions when diagnosing runtime state.
4. Keep quick references aligned with production practices such as clear version IDs and explicit rollout steps.

## Principles for Fast Reference Material

1. Keep commands readable and use long flags.
2. Prefer service and version scoped investigation over aggregate guesses.
3. Use built-in runtime context such as service and version variables where possible.
4. Treat limits as design inputs, not trivia discovered only during incidents.
5. Pair quick references with the operational pages when a decision has production impact.

!!! tip
    Reference pages are fastest when you already know the service, version, and recent change that might explain the behavior. Start by identifying those three facts.

## See Also

- [Operations Index](../operations/index.md)
- [Monitoring](../operations/monitoring.md)
- [Version Management](../operations/version-management.md)
- [Platform Index](../platform/index.md)
- [Best Practices Index](../best-practices/index.md)

## Sources

- [App Engine documentation](https://cloud.google.com/appengine/docs)
- [gcloud app command group](https://cloud.google.com/sdk/gcloud/reference/app)
- [Cloud Logging documentation](https://cloud.google.com/logging/docs)
