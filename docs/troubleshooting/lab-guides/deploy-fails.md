# Lab Guide: Deploy Fails

## Lab Metadata

| Field | Value |
|---|---|
| Scenario | Deploy Fails |
| Recommended environment | non-production App Engine project |
| Primary variables | `$PROJECT_ID`, `$SERVICE_NAME`, `$VERSION_ID`, `$REGION` |
| Core tools | `gcloud`, Cloud Logging, Cloud Monitoring, Cloud Trace |
| Success condition | you can explain the symptom, evidence, mitigation, and validation path |
| Rollback plan | keep one known-good version ready for immediate traffic restoration |

## Background

### Why

Reproduce a failed deployment by introducing a deterministic startup or configuration problem and practice proving whether the failure is control-plane or runtime health related.

### Platform behavior

- App Engine incidents are easier to understand when you compare one failing version with one known-good version.
- This lab is intentionally small enough to be reversible.
- The point is not only to fix the issue, but to prove why the fix matches the evidence.
- Most App Engine troubleshooting mistakes happen when operators skip service and version scoping.

### Diagram

```mermaid
flowchart LR
    A[Known-good version] --> B[Controlled fault injection]
    B --> C[Observable symptom]
    C --> D[Evidence collection]
    D --> E[Mitigation and validation]
```

### Pre-lab checks

- Confirm billing, APIs, and IAM are already functional in the test project.
- Verify you know how to return traffic to the previous stable version.
- Keep notes with exact timestamps for every change in the lab.

## Hypothesis

- The symptom can be reproduced with one controlled change.
- Version-aware logs and platform metadata will isolate the fault faster than broad project-wide searching.
- The recovery step will be obvious once the evidence is scoped correctly.
- A narrow rollback or config correction should restore healthy behavior without unrelated changes.

## Runbook

1. Prepare a safe test service or test project and record the current stable `$VERSION_ID`.
2. Deploy a known-good version and validate the happy path with the default service URL or intended test hostname.
3. Record baseline latency, status codes, and version routing so you can compare later.
4. Introduce one reversible fault related to **deploy fails**.
5. Deploy the faulty version with a new `$VERSION_ID` and note the UTC timestamp.
6. Observe the symptom through logs, request behavior, or health checks.
7. Capture version-scoped evidence with these baseline commands:

```bash
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app services describe $SERVICE_NAME --project=$PROJECT_ID
gcloud app logs read --service=$SERVICE_NAME --version=$VERSION_ID --project=$PROJECT_ID --limit=100
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID"' --project=$PROJECT_ID --limit=50
```

8. Compare the failing version with the previous stable version and write down the strongest supporting and disproving signals.
9. Decide whether the symptom is control plane, routing, runtime, or dependency dominated.
10. Apply the smallest mitigation that should restore healthy behavior.
11. Validate on the same path, service, and hostname used to reproduce the issue.
12. Record what evidence would have allowed faster diagnosis next time.

## Analysis

- What exact change introduced the fault?
- Did the first symptom appear at deploy time, routing time, startup time, or request time?
- Which evidence source proved the failure domain fastest?
- Which mitigation restored user-facing health first?
- What would have been misleading if you had searched only at project scope?

| Analysis lens | Question |
|---|---|
| Scope | Did you lock onto one service and one version early enough? |
| Timeline | Did the error begin exactly when the fault was introduced? |
| Causality | Which log line or platform event most clearly connected cause to symptom? |
| Recovery | What proof showed the mitigation actually worked? |

## Cleanup

- Return traffic to the stable version or redeploy a known-good configuration.
- Remove temporary diagnostic settings that should not remain enabled.
- Delete intentionally bad versions if your cost and retention policy allows it.
- Update your runbook notes with the strongest evidence pattern from the lab.
- Capture one prevention action that should be added to the real operational checklist.

## See Also

- [Lab Guides Index](./index.md)
- [Playbook: Deploy Fails](../playbooks/deployment-availability/deploy-fails.md)
- [Cloud Logging Query Library](../cloud-logging/index.md)
- [Troubleshooting Method](../methodology/troubleshooting-method.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
