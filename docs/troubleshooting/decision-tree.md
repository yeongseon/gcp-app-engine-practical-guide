# Decision Tree

Use this page when you need a symptom-first route to the right evidence source and the right playbook.

```mermaid
flowchart TD
    A[Observed symptom] --> B{What changed?}
    B -->|Deploy or config| C[Check versions, traffic, audit logs]
    B -->|No recent change| D[Check runtime, dependency, and network evidence]
    C --> E{What is user impact?}
    D --> E
    E -->|Deploy failed| F[Deployment branch]
    E -->|5xx or restart loop| G[Runtime branch]
    E -->|Slow requests or burst pain| H[Performance branch]
    E -->|Domain or backend access issue| I[Networking branch]
```

## Deployment Branch

| If you see | Ask first | Next page |
|---|---|---|
| `gcloud app deploy` fails | did version creation fail, or did health checks fail after creation? | [First 10 Minutes: Deployment Failures](./first-10-minutes/deployment-failures.md) |
| New version exists but should not serve | was traffic promoted automatically or manually? | [Version Rollback](./playbooks/deployment-availability/version-rollback.md) |
| Canary acts differently | is traffic split by cookie, IP, or random allocation? | [Traffic Split Issues](./playbooks/deployment-availability/traffic-split-issues.md) |

## Runtime Branch

```mermaid
flowchart LR
    A[5xx or unhealthy instance] --> B{Startup or after serving starts?}
    B -->|Startup| C[Deploy fails, restart loop, warmup timeout]
    B -->|Serving| D[High latency, memory, CPU, scaling bottleneck]
```

- Startup path: inspect startup logs, entrypoint, health checks, and warmup behavior.
- Serving path: inspect request logs, trace, memory or CPU metrics, and dependency timing.

## Networking Branch

| Symptom | Fast discriminator | Next page |
|---|---|---|
| Custom domain returns TLS or DNS error | does the hostname resolve and is the mapping active? | [Custom Domain SSL](./playbooks/networking/custom-domain-ssl.md) |
| Private backend unreachable | does the service use the expected connector and egress mode? | [VPC Connector Issues](./playbooks/networking/vpc-connector-issues.md) |
| Outbound calls time out | is the destination public, private, or firewall restricted? | [Egress Connectivity](./playbooks/networking/egress-connectivity.md) |
| Requests blocked before app code | are App Engine firewall rules or external load balancer rules in scope? | [Firewall Rules](./playbooks/networking/firewall-rules.md) |

## Performance Branch

| Symptom | Best first evidence | Next page |
|---|---|---|
| latency increased after deploy | version-scoped slow request logs and trace | [High Latency](./playbooks/performance/high-latency.md) |
| requests fail under burst | instance count, warmup, autoscaling thresholds | [Scaling Bottleneck](./playbooks/performance/scaling-bottleneck.md) |
| memory errors or OOM-style resets | logs with allocation failures, instance replacement | [Memory Exhaustion](./playbooks/performance/memory-exhaustion.md) |
| CPU-bound handlers | trace and CPU metrics | [CPU Throttling](./playbooks/performance/cpu-throttling.md) |
| cold start visible to users | request pattern and warmup frequency | [Cold Start Latency](./playbooks/performance/cold-start-latency.md) |

## Decision Shortcuts

1. If the symptom started exactly after deployment, always inspect version history before digging into application code.
2. If only one hostname is affected, start at the edge and work inward.
3. If only one backend-dependent route is affected, jump directly to dependency evidence.
4. If the issue appears only under burst, include scaling evidence from the start.

## Recommended Evidence Bundle

```bash
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app logs read --service=$SERVICE_NAME --version=$VERSION_ID --project=$PROJECT_ID --limit=100
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME"' --project=$PROJECT_ID --limit=50
gcloud app services describe $SERVICE_NAME --project=$PROJECT_ID
```

## When to Skip the Tree

Go directly to a playbook when:

- you already know the failing version
- the symptom is a repeated incident category
- the incident requires one specific control such as rollback, domain mapping, or connector validation

## See Also

- [Troubleshooting Hub](./index.md)
- [Mental Model](./mental-model.md)
- [Quick Diagnosis Cards](./quick-diagnosis-cards.md)
- [First 10 Minutes](./first-10-minutes/index.md)
- [Playbooks](./playbooks/index.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/standard/splitting-traffic](https://cloud.google.com/appengine/docs/standard/splitting-traffic)
