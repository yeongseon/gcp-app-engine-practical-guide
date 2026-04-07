# Custom Domain SSL

Use this playbook when a custom hostname does not resolve correctly, serves the wrong App Engine service, or shows certificate and HTTPS failures.

```mermaid
flowchart LR
    A[Custom Domain SSL] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Assuming a healthy appspot URL proves the custom domain path is healthy.
- Changing App Engine traffic when the problem is DNS or certificate provisioning.
- Interpreting browser cache or stale DNS as persistent platform misrouting.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| DNS not aligned to domain mapping | hostname resolution or visibility is inconsistent | DNS correction makes the mapping reachable |
| Certificate not provisioned or not yet active | mapping exists but HTTPS remains unhealthy | certificate state becomes active after DNS is correct |
| Wrong mapping target | hostname reaches App Engine but the wrong service or version appears | mapping correction restores expected routing |
| Front-door design confusion | multiple ingress paths or external load balancing create mixed results | testing one documented ingress path removes ambiguity |

## What to Check First

- List domain mappings and describe the affected hostname to confirm the target service.
- Check managed certificate state before changing App Engine traffic.
- Verify whether the failure is DNS resolution, certificate provisioning, or wrong-content routing.
- Compare the custom domain result with the default appspot hostname.


```bash
gcloud app domain-mappings list --project=$PROJECT_ID
gcloud app domain-mappings describe $DOMAIN --project=$PROJECT_ID
gcloud app ssl-certificates list --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID"' --project=$PROJECT_ID --limit=20
```

## Evidence to Collect

- domain mapping state
- certificate provisioning state
- hostname resolution results
- response headers or content from the mapped host
- service traffic configuration if wrong content appears


| Evidence | Why it matters |
|---|---|
| domain mapping target and state | confirms whether the hostname points at the intended App Engine service |
| certificate provisioning status | shows whether HTTPS can succeed yet or is waiting on validation |
| DNS record verification results | proves whether public DNS matches App Engine mapping requirements |
| SSL provisioning and cutover timeline | aligns hostname changes with when TLS failures began or ended |

## Validation and Disproof by Hypothesis

- **DNS not aligned to domain mapping**: validate with hostname resolution or visibility is inconsistent; disprove when dns correction makes the mapping reachable.
- **Certificate not provisioned or not yet active**: validate with mapping exists but https remains unhealthy; disprove when certificate state becomes active after dns is correct.
- **Wrong mapping target**: validate with hostname reaches app engine but the wrong service or version appears; disprove when mapping correction restores expected routing.
- **Front-door design confusion**: validate with multiple ingress paths or external load balancing create mixed results; disprove when testing one documented ingress path removes ambiguity.


## Likely Root Cause Patterns

- DNS records do not match mapping guidance
- certificate waits on public DNS visibility
- hostname mapped to an unintended service boundary
- operators mixed external load balancer configuration with App Engine domain mapping


## Immediate Mitigations

- Correct DNS first and wait for certificate state to converge.
- Route users to the appspot host temporarily only if business impact demands it and policy allows.
- Fix the mapping target rather than changing app traffic blindly.
- Document one authoritative public ingress path during incident response.


## Prevention

- Record domain mapping ownership and change procedures.
- Monitor certificate state and hostname availability after changes.
- Keep domain cutovers small and reversible.
- Validate both DNS and HTTPS before announcing hostname changes.


## See Also

- [Playbooks Index](../index.md)
- [Quick Diagnosis Cards](../../quick-diagnosis-cards.md)
- [Lab Guide: Custom Domain SSL](../../lab-guides/custom-domain-ssl.md)
- [Python Custom Domain Tutorial](../../../language-guides/python/07-custom-domain-ssl.md)

## Sources

- [cloud.google.com/appengine/docs/standard/mapping-custom-domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
- [cloud.google.com/appengine/docs/standard/connecting-vpc](https://cloud.google.com/appengine/docs/standard/connecting-vpc)
- [cloud.google.com/vpc/docs/serverless-vpc-access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
- [cloud.google.com/appengine/docs/standard/using-firewalls](https://cloud.google.com/appengine/docs/standard/using-firewalls)
