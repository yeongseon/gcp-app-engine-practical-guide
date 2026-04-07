# Traffic Splitting

Traffic splitting is one of the most important App Engine production controls because it lets you expose a new version gradually instead of promoting it all at once.

App Engine can split traffic between versions within the same service by IP address, cookie, or random allocation. The choice affects session stickiness, canary quality, and rollback behavior.

## Why Traffic Splitting Matters

```mermaid
flowchart LR
    A[Deploy new version] --> B[Send limited traffic]
    B --> C[Observe metrics and logs]
    C --> D[Increase or remove traffic]
    D --> E[Promote or roll back]
```

Traffic splitting is the operational bridge between a successful deployment and a safe release.

## Splitting Methods

| Method | How requests are assigned | Best fit | Operational tradeoff |
|---|---|---|---|
| IP | Uses source IP to keep a client on one version | Broad user canaries without app changes | Shared NAT can skew distribution |
| Cookie | Uses App Engine cookie-based affinity | Browser-based testing and sticky user journeys | Depends on cookie-capable clients |
| Random | Chooses a version per request probabilistically | API workloads and fast statistical sampling | Same user may hit different versions |

## Mental Model

```mermaid
flowchart TB
    A[Service receives request] --> B{Splitting rule}
    B -->|IP| C[Consistent client bucket]
    B -->|Cookie| D[Sticky browser client]
    B -->|Random| E[Independent request routing]
    C --> F[Version A or B]
    D --> F
    E --> F
```

The method should match the question you are trying to answer:

- Do I want the same user to stay on the same version during a session?
- Do I need statistically broad coverage quickly?
- Will many users arrive from shared corporate or carrier NAT ranges?

## IP Splitting

IP splitting is often the easiest production canary option because it gives repeat users a stable experience without application code changes.

Example:

```bash
gcloud app services set-traffic $SERVICE_NAME \
    --project=$PROJECT_ID \
    --splits $VERSION_ID=0.1,stable=0.9 \
    --split-by=ip
```

Use IP splitting when:

- you want user-level consistency
- sessions span multiple requests
- you do not want the application to manage feature cookies just for rollout

Watch out for:

- large organizations behind one egress IP
- mobile carriers or proxies changing the effective client IP mix
- low-volume services where small populations distort the sample

## Cookie Splitting

Cookie splitting is useful when you need sticky browser behavior across requests and want better session continuity than random routing.

Example:

```bash
gcloud app services set-traffic $SERVICE_NAME \
    --project=$PROJECT_ID \
    --splits $VERSION_ID=0.05,stable=0.95 \
    --split-by=cookie
```

Use cookie splitting when:

- front-end flows must stay coherent across several steps
- operators or QA teams need repeatable browser testing against a canary
- you want rollout behavior that aligns with session-driven UI paths

It is less useful for non-browser clients unless they preserve cookies reliably.

## Random Splitting

Random splitting evaluates each request independently.

Example:

```bash
gcloud app services set-traffic $SERVICE_NAME \
    --project=$PROJECT_ID \
    --splits $VERSION_ID=0.02,stable=0.98 \
    --split-by=random
```

Use random splitting when:

- the service is stateless
- API requests are short-lived and independent
- you want faster distribution across large request volumes

Avoid it for workflows where the same user must remain on one version from login through completion.

## Gradual Rollout Patterns

| Risk level | Example progression | Notes |
|---|---|---|
| Low | 10% → 50% → 100% | Suitable for small isolated fixes |
| Moderate | 1% → 5% → 25% → 50% → 100% | Good default for production APIs |
| High | 0% smoke test → 1% → 2% → 5% → 10% → 25% | Best for schema, auth, or routing changes |

## Recommended Rollout Flow

```mermaid
flowchart TD
    A[Deploy version] --> B[Smoke test with no or minimal traffic]
    B --> C[Set initial split]
    C --> D[Observe latency errors traces]
    D --> E{Healthy?}
    E -->|Yes| F[Increase split]
    E -->|No| G[Shift traffic back]
    F --> H{At 100%?}
    H -->|No| D
    H -->|Yes| I[Keep old version during confidence window]
```

## What to Observe During a Canary

Monitor at least these categories for the canary version and the stable version side by side:

- request latency percentiles
- HTTP 5xx and application error rate
- startup and warmup failures
- downstream dependency saturation
- trace spans that become longer or fail more often
- log messages tied to configuration or secret access

## Rollback Rules

Rollback should be traffic-based first.

Good rollback criteria include:

- error rate increases beyond the SLO budget
- p95 or p99 latency regresses materially
- startup failures appear in the new version only
- backend quota exhaustion begins after exposure

Rollback example:

```bash
gcloud app services set-traffic $SERVICE_NAME \
    --project=$PROJECT_ID \
    --splits stable=1
```

## Common Mistakes

- using random splitting for multi-step stateful user flows
- deleting the previous stable version before the confidence window ends
- treating a successful deploy as proof that 100% promotion is safe
- evaluating only aggregate metrics instead of comparing stable versus canary
- changing scaling and application behavior at the same time without clear attribution

!!! tip
    The best canary compares two versions under the same service boundary with a single clear question: does the new version behave at least as well as the current stable version?

## Operational Checklist

- Stable version ID is known before rollout begins.
- Initial split percentage matches the risk of the change.
- Split method matches workload behavior.
- Dashboards and logs are filtered by version.
- Rollback command is prepared in advance.

## See Also

- [Version Management](./version-management.md)
- [Monitoring](./monitoring.md)
- [Scaling Configuration](./scaling-configuration.md)
- [Platform: Services and Versions](../platform/services-and-versions.md)
- [Best Practices: Deployment](../best-practices/deployment.md)

## Sources

- [App Engine splitting traffic](https://cloud.google.com/appengine/docs/splitting-traffic)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [Deploying your app](https://cloud.google.com/appengine/docs/standard/testing-and-deploying-your-app)
