# Scaling Issues

Use this checklist when latency or errors appear mostly during bursts, after idle periods, or while new instances are warming up.

```mermaid
flowchart TD
    A[Symptom reported] --> B[Contain impact]
    B --> C[Collect version-aware evidence]
    C --> D[Choose rollback, mitigation, or deeper playbook]
```

## Minute 0-2: Scope the Incident

- Identify the affected `$SERVICE_NAME`, suspected `$VERSION_ID`, and first observed UTC timestamp.
- Confirm whether the default appspot URL, custom domain, or both are impacted.
- Decide whether one route, one hostname, or all traffic is failing.

## Minute 2-4: Stabilize User Impact

- Freeze risky changes while the incident is active.
- Prefer traffic rollback or traffic reduction if the newest version is strongly implicated.
- Avoid repeated deploy attempts until you know whether the previous deploy created a new version.

## Minute 4-6: Collect Core Evidence

```bash
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND (httpRequest.latency>="1s" OR httpRequest.requestUrl="/_ah/warmup")' --project=$PROJECT_ID --limit=50
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
```

## Minute 6-8: Test the First Three Hypotheses

- Confirm whether slow requests line up with warmup or instance churn.
- Check whether the service has enough warm capacity for the burst profile.
- Separate cold-start effects from backend saturation.


## Minute 8-10: Decide the Next Move

| Condition | Recommended action |
|---|---|
| One new version is clearly bad | rollback traffic or stop promotion |
| Stable and canary both show the same symptom | inspect shared dependency or edge change |
| Evidence is incomplete | expand the time window, not the search scope |
| User impact is still growing | escalate to the matching playbook and consider incident response controls |

## Escalate With Context

Carry these facts into the deeper playbook:

- affected service and version
- earliest known bad timestamp
- whether rollback is already possible
- whether the issue is startup, serving, scaling, or networking focused

## See Also

- [First 10 Minutes Index](./index.md)
- [Decision Tree](../decision-tree.md)
- [Evidence Map](../evidence-map.md)
- [Matching Playbook](../playbooks/performance/scaling-bottleneck.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
