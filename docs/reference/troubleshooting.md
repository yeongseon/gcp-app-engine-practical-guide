# Troubleshooting Quick Reference

This page is a compact symptom-to-check reference for common App Engine problems. Use it when you need a fast starting point before diving into deeper operational or troubleshooting material.

## Fast Triage Flow

```mermaid
flowchart TD
    A[Symptom] --> B[Identify service and version]
    B --> C[Check recent deploy or traffic change]
    C --> D[Check metrics and logs]
    D --> E[Check config or dependency path]
    E --> F[Rollback, tune, or fix]
```

## Symptom Matrix

| Symptom | Check first | Likely focus area |
|---|---|---|
| New errors after deploy | version-specific logs and traffic split | rollout or config regression |
| Latency spike | instance trend, cold starts, trace | scaling or dependency slowdown |
| Only one route failing | handler config and recent code change | route-specific application issue |
| Background work backing up | queue depth, retry logs, worker version | task routing or dependency failure |
| Admin app unexpectedly public | IAP and routing config | exposure or policy drift |

## Deployment and Version Problems

Check:

- which `$VERSION_ID` is receiving traffic
- whether the issue appeared immediately after promotion
- startup logs for the affected version
- whether the previous stable version is still available for rollback

Likely actions:

- reduce or remove canary traffic
- compare stable and canary logs
- review `app.yaml` and environment variable changes

## Latency and Scaling Problems

Check:

- p95 and p99 latency rather than averages
- instance count trend by version
- cold-start or startup-related log entries
- downstream database or API latency in traces

Likely actions:

- raise warm baseline if startup is the main cause
- cap max scale if a backend is saturating
- optimize slow handlers or dependent calls

## 5xx or Crash Symptoms

Check:

- exception and stack-trace logs
- version-specific startup failure messages
- secret, IAM, or API permission errors
- whether only one service is affected or all services are affected

Likely actions:

- roll back traffic if the issue is new-version specific
- fix service account permissions if access was denied
- review runtime compatibility if a recent update changed dependencies

## Routing and Configuration Problems

Check:

- `dispatch.yaml` changes
- service names in deployment config
- environment variables introduced or removed recently
- cron or task handler targets after release

Likely actions:

- correct routing rules
- redeploy the affected configuration file
- restore missing environment configuration

## Security and Access Problems

Check:

- IAP status and user access bindings
- service account identity and recent IAM changes
- access-denied logs from backend services
- whether a path is public when it should be internal-only

Likely actions:

- restore intended access policy
- remove excess privilege or add missing least-privilege role
- confirm secret access and backend permissions

## Background Work Problems

Check:

- cron execution logs
- Cloud Tasks queue depth and retry count
- whether the task handler version changed recently
- whether handlers are idempotent under retry

Likely actions:

- route tasks back to a stable worker version
- reduce enqueue rate or concurrency
- fix downstream timeout or authentication failures

## Minimal Evidence Set

```mermaid
flowchart LR
    A[Service] --> B[Version]
    B --> C[Recent change]
    C --> D[Metrics]
    D --> E[Logs]
    E --> F[Trace or config]
```

Before escalating, collect:

- affected service name
- affected version ID
- deployment or traffic change time
- one example failing request or task
- relevant logs and dashboard screenshot or query results

!!! tip
    Most App Engine troubleshooting becomes faster once you stop asking “is the app broken?” and start asking “which service version changed, and what evidence differs from the last known-good version?”

## See Also

- [Operations: Monitoring](../operations/monitoring.md)
- [Operations: Traffic Splitting](../operations/traffic-splitting.md)
- [Operations: Security Operations](../operations/security-operations.md)
- [Cloud Logging Queries](./cloud-logging-queries.md)
- [App Engine Diagnostics](./app-engine-diagnostics.md)

## Sources

- [App Engine monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [App Engine troubleshooting](https://cloud.google.com/appengine/docs/flexible/troubleshooter)
