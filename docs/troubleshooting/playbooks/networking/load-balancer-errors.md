# Load Balancer Errors

Use this playbook when an external HTTPS load balancer or another front-door layer is placed in front of App Engine and users see gateway-style failures, wrong host routing, or inconsistent ingress behavior.

```mermaid
flowchart LR
    A[Load Balancer Errors] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Assuming App Engine owns every ingress behavior when an external load balancer sits in front.
- Changing App Engine traffic split before proving whether the front door reached the intended backend.
- Treating custom-domain mapping and external load balancing as the same configuration surface.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Frontend routing misconfiguration | some hosts or paths go to the wrong backend service | load-balancer rule correction restores consistent routing |
| Backend health or App Engine readiness issue | the load balancer reaches App Engine but backends are unhealthy | App Engine health evidence explains the gateway errors |
| TLS or certificate issue at the load balancer | errors occur before the request reaches App Engine | frontend certificate or policy fix resolves the symptom |
| Split ingress architecture | some users hit direct App Engine mapping and others hit the external load balancer | one documented ingress path removes inconsistent behavior |

## What to Check First

- Confirm that the failing hostname reaches an external HTTPS load balancer rather than direct App Engine domain mapping.
- List URL maps, backend services, and health checks to identify the active front-door configuration.
- Check whether App Engine receives the failing requests at all.
- Compare backend health with App Engine readiness before changing service traffic.


```bash
gcloud compute url-maps list --project=$PROJECT_ID
gcloud compute backend-services list --global --project=$PROJECT_ID
gcloud compute health-checks list --project=$PROJECT_ID
gcloud logging read 'resource.type="http_load_balancer" OR resource.type="gae_app"' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- external load balancer routing configuration
- App Engine request presence or absence
- frontend certificate state
- backend health evidence
- hostname-specific user reports


| Evidence | Why it matters |
|---|---|
| URL map host and path routing | shows whether the front door sends the request to the intended backend |
| backend health-check results | distinguishes edge routing failure from unhealthy App Engine backends |
| load-balancer versus App Engine log presence | proves whether the request dies at the edge or reaches the app |
| frontend TLS and hostname timeline | aligns certificate or policy changes with gateway-style failures |

## Validation and Disproof by Hypothesis

- **Frontend routing misconfiguration**: validate with some hosts or paths go to the wrong backend service; disprove when load-balancer rule correction restores consistent routing.
- **Backend health or App Engine readiness issue**: validate with the load balancer reaches app engine but backends are unhealthy; disprove when app engine health evidence explains the gateway errors.
- **TLS or certificate issue at the load balancer**: validate with errors occur before the request reaches app engine; disprove when frontend certificate or policy fix resolves the symptom.
- **Split ingress architecture**: validate with some users hit direct app engine mapping and others hit the external load balancer; disprove when one documented ingress path removes inconsistent behavior.


## Likely Root Cause Patterns

- frontend host rule drift
- backend health reflects App Engine readiness problems
- mixed ingress designs confuse operators and users
- TLS issue exists at the load balancer rather than App Engine


## Immediate Mitigations

- Route traffic through one known-good ingress path during the incident.
- Fix frontend routing before changing service versions.
- Rollback App Engine traffic only if version-specific health evidence supports it.
- Communicate clearly whether the incident is edge or application owned.


## Prevention

- Document every public hostname and its ingress path.
- Validate backend health after both load balancer and App Engine changes.
- Avoid overlapping ingress designs unless operationally necessary.
- Keep frontend and application ownership boundaries explicit.


## See Also

- [Playbooks Index](../index.md)
- [Custom Domain SSL](./custom-domain-ssl.md)
- [Firewall Rules](./firewall-rules.md)
- [Architecture Overview](../../architecture-overview.md)

## Sources

- [cloud.google.com/load-balancing/docs/https/troubleshooting-ext-https-lbs](https://cloud.google.com/load-balancing/docs/https/troubleshooting-ext-https-lbs)
- [cloud.google.com/appengine/docs/standard/mapping-custom-domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
- [cloud.google.com/appengine/docs/standard/connecting-vpc](https://cloud.google.com/appengine/docs/standard/connecting-vpc)
- [cloud.google.com/vpc/docs/serverless-vpc-access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
- [cloud.google.com/appengine/docs/standard/using-firewalls](https://cloud.google.com/appengine/docs/standard/using-firewalls)
