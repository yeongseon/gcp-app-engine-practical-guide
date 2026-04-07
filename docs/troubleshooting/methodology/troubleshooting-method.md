# Troubleshooting Method

Use this method when you want a repeatable App Engine investigation flow that produces evidence quickly and avoids jumping between unrelated theories.

```mermaid
flowchart LR
    A[Scope] --> B[Collect evidence]
    B --> C[Form competing hypotheses]
    C --> D[Test one by one]
    D --> E[Mitigate and validate]
```

## Step 1: Scope the Incident

- Identify the affected `$SERVICE_NAME`, `$VERSION_ID`, hostname, and UTC time window.
- State the user-visible symptom in one sentence.
- Decide whether the problem is most likely deployment, runtime, performance, or networking focused.

## Step 2: Collect Narrow Evidence

| Evidence type | Question answered |
|---|---|
| Version inventory | what changed and which version is live? |
| Request logs | what failed for users? |
| Application logs | what failed inside the process? |
| Audit logs | which operator or CI action changed the platform? |
| Metrics and trace | is the issue capacity, latency, or dependency timing? |

## Step 3: Write Competing Hypotheses

A strong hypothesis is specific enough to disprove.

Examples:

- The canary version fails startup because it cannot read a required secret.
- Latency increased because warm capacity is too low for the burst profile.
- The custom domain fails because DNS is not yet aligned to the mapping.

## Step 4: Test in Priority Order

```mermaid
sequenceDiagram
    participant Op as Operator
    participant Logs as Logs and metrics
    participant Hyp as Hypothesis list
    Op->>Logs: Collect scoped evidence
    Logs-->>Op: Strongest signal
    Op->>Hyp: Test top hypothesis
    Hyp-->>Op: Support or reject
```

Priority rules:

1. Test reversible mitigations first when user impact is active.
2. Test the newest change first if the timeline supports it.
3. Test the narrowest blast-radius explanation before the global one.

## Step 5: Mitigate Before Perfect Explanation

Mitigation examples:

- rollback traffic to a known-good version
- reduce blast radius by disabling a risky route or feature
- correct connector or domain mapping configuration
- restore backend access while root-cause analysis continues

## Step 6: Validate Recovery

- Re-run the same query or path that demonstrated failure.
- Validate on the same hostname and route.
- Confirm whether stable and canary behavior diverged as expected.
- Record the evidence that proves improvement, not just the action taken.

## Anti-Patterns

- changing multiple settings at once
- reading project-wide logs before service and version scope
- assuming deployment success equals serving success
- declaring root cause from one stack trace without corroborating evidence

## Standard Incident Bundle

```bash
gcloud app services describe $SERVICE_NAME --project=$PROJECT_ID
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app logs read --service=$SERVICE_NAME --version=$VERSION_ID --project=$PROJECT_ID --limit=100
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME"' --project=$PROJECT_ID --limit=50
```

## See Also

- [Troubleshooting Hub](../index.md)
- [Evidence Map](../evidence-map.md)
- [Log Sources Map](./log-sources-map.md)
- [Playbook Catalog](../playbooks/index.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
