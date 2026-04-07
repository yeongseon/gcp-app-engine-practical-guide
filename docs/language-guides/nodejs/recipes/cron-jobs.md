# Recipe: Cron Jobs

Use this recipe to run scheduled HTTP tasks against your App Engine service.

## Architecture

```mermaid
flowchart LR
A[cron.yaml schedule] --> B[App Engine cron service]
B --> C[Express endpoint]
```

## `cron.yaml` Example

```yaml
cron:
  - description: daily cleanup
    url: /tasks/daily-cleanup
    schedule: every day 02:00
    target: default
```

## Express Example

```javascript
import express from 'express';

const app = express();

app.get('/tasks/daily-cleanup', async (req, res) => {
console.log(JSON.stringify({
severity: 'INFO',
message: 'daily cleanup started'
}));

res.status(200).json({ started: true });
});
```

## Deploy the Cron Configuration

```bash
gcloud app deploy cron.yaml --project=$PROJECT_ID
```

## Design Notes

- keep scheduled handlers idempotent
- log start and completion states
- move long-running or retry-heavy work into Cloud Tasks if needed

## Good Scheduled Jobs

- nightly cleanup
- quota resets
- report generation kickoff
- cache refreshes for known hot data

## Validation Checklist

- `cron.yaml` deployed successfully
- route exists on the intended target service
- logs show the expected schedule firing pattern
- retries do not corrupt data

## Operational Note

Keep cron handlers fast and deterministic. If the job expands in scope, let cron trigger Cloud Tasks instead of doing all work in one request.

That pattern keeps scheduling simple while preserving retries and better execution control.


## Failure Modes to Watch

- `cron.yaml` pointing at a path or target service that no longer matches the deployed Express handler.
- One schedule firing again before the previous Node.js job finished, causing overlapping runs and duplicate work.
- Time-based logic assuming local business time while App Engine cron schedules are evaluated differently than the application expects.
- Scheduled handlers doing too much inline work instead of handing off to Cloud Tasks, which makes retries and timeouts harder to control.

## Validation Steps

- Deploy `cron.yaml`, then invoke the scheduled route manually to confirm the path and target service still match the current Express app.
- Review one real schedule execution in logs and compare the observed trigger time with the business timezone the job is meant to represent.
- Simulate a long-running execution or add a temporary lock so you can see whether overlapping runs would corrupt data.
- Verify that any follow-on Cloud Tasks or downstream side effects can be repeated safely if cron retries or operators rerun the job.

## See Also

- [Cloud Tasks](./cloud-tasks.md)
- [04 Logging and Monitoring](../04-logging-monitoring.md)
- [06 CI/CD](../06-ci-cd.md)

## Sources

- [Scheduling jobs with cron.yaml](https://cloud.google.com/appengine/docs/standard/scheduling-jobs-with-cron-yaml)
- [App Engine documentation](https://cloud.google.com/appengine/docs)
