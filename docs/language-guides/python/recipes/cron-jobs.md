# Recipe: Schedule Jobs with cron.yaml

Use App Engine cron for scheduled HTTP triggers such as cleanup tasks, digest generation, or periodic synchronization.
It works best when the scheduled endpoint is idempotent and fast to reason about.

## Good Use Cases

- scheduled cleanup endpoints
- daily report generation triggers
- periodic refresh or synchronization kickoffs

## Scheduling Flow

```mermaid
flowchart LR
A[cron.yaml schedule] --> B[App Engine cron service]
B --> C[HTTP endpoint in Flask app]
```

## Example cron.yaml

```yaml
cron:
  - description: daily cleanup
    url: /internal/jobs/cleanup
    schedule: every day 02:00
```

## Handler Design Notes

Keep the cron target endpoint small and deterministic.
If the real work may take longer or need stronger retry control, let cron trigger Cloud Tasks rather than doing everything inline.

## Design Guidance

- protect cron-target endpoints from normal public use
- keep handlers idempotent because reruns happen in real operations
- move long or retry-heavy work from cron into Cloud Tasks if needed

## Validation Checklist

- `cron.yaml` deploys successfully
- the target endpoint exists in the correct service
- logs clearly distinguish cron traffic from user traffic
- repeated runs do not create duplicate side effects

## Operational Tip

Use cron to trigger a small control-plane action, not a long execution path.
For larger jobs, let cron enqueue Cloud Tasks or publish a Pub/Sub event.

## Verification

```bash
gcloud app deploy cron.yaml --project=$PROJECT_ID
```

## Common Failure Modes

- using cron for long-running work that should be queued
- exposing cron handlers as ordinary public endpoints
- missing idempotency for scheduled jobs that may run more than once

## Release Tip

Review `cron.yaml` in the same release as the handler code that it calls.
That avoids schedules targeting endpoints that no longer exist.

## Scope Reminder

Cron is a scheduler, not a distributed job system.
Use it to trigger work intentionally, then hand off more complex execution to the right background mechanism.


## Failure Modes to Watch

- `cron.yaml` syntax, timezone, or schedule expressions are valid-looking but do not represent the actual intended run cadence.
- A paused deploy window or disabled service causes missed schedules that the team notices only after stale data appears.
- Cron handlers overlap because the previous run has not finished before the next schedule fires.
- The cron target URL points at the wrong service or a renamed endpoint after a release.

## Validation Steps

1. Deploy `cron.yaml` and verify the schedule, timezone, and target URL shown in configuration match the intended job design.
2. Invoke the cron handler manually once to confirm the endpoint still exists and behaves correctly before waiting for schedule time.
3. Review logs around a scheduled run to confirm cron traffic is identifiable and reaches the expected service and version.
4. Check whether a second execution could start before the first completes, and document the queueing or idempotency protection in place.


## Design Notes

- Keep cron handlers small and deterministic; use Cloud Tasks or Pub/Sub when the scheduled work needs richer retry or fan-out behavior.
- Treat schedule definitions and handler URLs as one contract so endpoint renames cannot silently break scheduled automation.
- Design scheduled jobs to tolerate missed or repeated runs because operational reality rarely matches perfect cadence.
- Expose last-run, success, and duration signals so the team can detect silent schedule failures quickly.

## See Also

- [Cloud Tasks](./cloud-tasks.md)
- [Cloud Logging](./cloud-logging.md)
- [Operations: Cron and Task Queues](../../../operations/cron-and-task-queues.md)

## Sources

- [Schedule cron jobs](https://cloud.google.com/appengine/docs/standard/scheduling-jobs-with-cron-yaml)
- [cron.yaml reference](https://cloud.google.com/appengine/docs/standard/reference/cron-yaml)
