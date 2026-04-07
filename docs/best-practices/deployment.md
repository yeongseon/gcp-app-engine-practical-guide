# Deployment Best Practices

App Engine deployments are safest when versions are treated as release artifacts and traffic movement is treated as a controlled operational step.

This is what makes App Engine strong for production rollout: deployment, promotion, canarying, and rollback are separate tools that can be combined deliberately.

## Recommended Deployment Flow

```mermaid
flowchart LR
    A[Build and validate] --> B[Deploy new version]
    B --> C[Observe without or with limited traffic]
    C --> D[Canary or split traffic]
    D --> E[Promote when healthy]
    E --> F[Retire old version after confidence window]
```

## Deploy Without Assuming Promotion Is Safe

The key operational question is not “Did the version deploy?” but “Should this version receive production traffic yet?”

For higher-risk changes, separate these actions:

1. create a new version
2. validate health and logs
3. send limited traffic
4. promote if healthy

## Use Traffic Splitting for Canary Releases

Traffic splitting is one of the most valuable App Engine features for production safety.

Example command shape:

```bash
gcloud app services set-traffic $SERVICE_NAME \
    --project=$PROJECT_ID \
    --splits stable=0.9,$VERSION_ID=0.1
```

Canary deployment is most useful when you also watch:

- error rate changes
- latency regressions
- startup failures
- backend saturation

## Promote Versions Intentionally

Promotion should happen only when:

- canary metrics are healthy
- startup and warmup behavior look normal
- no unexpected IAM or backend access failures appear
- rollback plan is confirmed

Promotion is not just an administrative step. It is the moment when the platform's routing behavior changes for users.

## Keep Rollback Fast and Boring

```mermaid
flowchart TD
    A[Regression detected] --> B[Shift traffic back to known-good version]
    B --> C[Verify recovery]
    C --> D[Investigate failed version out of band]
```

App Engine rollback is often simplest when it is traffic-based rather than rebuild-based.

That means you should:

- keep the previous stable version available during the confidence window
- use predictable version IDs
- know which version is the stable fallback before deployment begins

## Version Naming and Traceability

Good version IDs make operations easier.

Strong patterns include version labels tied to:

- build number
- deployment timestamp
- commit identity

Poor version naming makes rollback slower because operators spend incident time figuring out which version is safe.

## Deployment Validation Checklist

- New version starts cleanly.
- Structured logs show expected startup behavior.
- Health and latency look normal under initial traffic.
- Traffic split percentages are recorded and intentional.
- Stable rollback target remains available.

## Avoid “All-at-Once Unless It Breaks” Habits

All-at-once promotion may be acceptable for trivial low-risk changes, but it should not be the default mentality for production systems.

Safer default habits:

- canary for impactful changes
- gradual promotion for high-volume services
- explicit rollback criteria before rollout
- cleanup of stale versions after the rollout window ends

## Example Deployment Command

```bash
gcloud app deploy app.yaml \
    --project=$PROJECT_ID \
    --version=$VERSION_ID
```

Pair that with traffic control rather than treating deploy as the whole release process.

## Common Deployment Mistakes

- deploying directly to full traffic with no observation window
- deleting old versions too early
- using untraceable version IDs
- ignoring startup and warmup issues during canary analysis

!!! tip
    The best rollback is one you can perform by changing traffic, not by re-creating infrastructure or rebuilding old artifacts under pressure.

## See Also

- [Platform: Services and Versions](../platform/services-and-versions.md)
- [Platform: Request Lifecycle](../platform/request-lifecycle.md)
- [Best Practices: Production Baseline](./production-baseline.md)
- [Best Practices: Reliability](./reliability.md)
- [Best Practices: Scaling](./scaling.md)

## Sources

- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [Splitting traffic](https://cloud.google.com/appengine/docs/splitting-traffic)
- [Deploying an app](https://cloud.google.com/appengine/docs/standard/testing-and-deploying-your-app)
