# Firewall Rules

Use this playbook when requests are unexpectedly blocked, only some clients can reach the app, or backend connectivity depends on App Engine firewall behavior.

```mermaid
flowchart LR
    A[Firewall Rules] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Assuming request blocking always happens inside application code.
- Checking backend ACLs while forgetting App Engine firewall rules or ingress controls.
- Treating 403 responses from the app as proof that the platform path is healthy.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| App Engine firewall rule blocks traffic | affected client ranges fail before the app receives requests | rule correction restores access |
| Unexpected allow path or priority order | traffic behavior differs from intended policy order | rule evaluation order explains the mismatch |
| Backend firewall blocks egress or callback path | App Engine sends traffic but backend refuses it | backend ACL change restores the flow |
| Ingress path mismatch | custom domain or load balancer traffic bypasses assumed path | one consistent ingress design explains the symptom |

## What to Check First

- List App Engine firewall rules and verify their priority order before changing policy.
- Determine whether the rejected flow is inbound user traffic, outbound callback traffic, or private-backend return traffic.
- Check whether blocked requests appear in App Engine logs or are dropped before the app sees them.
- Review VPC firewall posture when private networking or load balancers are involved.


```bash
gcloud app firewall-rules list --project=$PROJECT_ID
gcloud compute firewall-rules list --project=$PROJECT_ID
gcloud compute networks list --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (httpRequest.status=403 OR textPayload:"denied" OR textPayload:"forbidden")' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- firewall rule list with priorities
- absence or presence of request logs
- client source pattern or network range
- backend ACL or security policy state
- ingress architecture context


| Evidence | Why it matters |
|---|---|
| App Engine firewall rule order and action | confirms which allow or deny rule should win for the affected clients |
| VPC firewall and network context | reveals whether private network policy blocks the expected path |
| request-log presence or absence | distinguishes platform-level blocking from application-level rejection |
| affected source ranges or hostnames | narrows the rule scope and prevents over-broad policy edits |

## Validation and Disproof by Hypothesis

- **App Engine firewall rule blocks traffic**: validate with affected client ranges fail before the app receives requests; disprove when rule correction restores access.
- **Unexpected allow path or priority order**: validate with traffic behavior differs from intended policy order; disprove when rule evaluation order explains the mismatch.
- **Backend firewall blocks egress or callback path**: validate with app engine sends traffic but backend refuses it; disprove when backend acl change restores the flow.
- **Ingress path mismatch**: validate with custom domain or load balancer traffic bypasses assumed path; disprove when one consistent ingress design explains the symptom.


## Likely Root Cause Patterns

- rule order misunderstood
- new allow or deny rule introduced without validation
- backend ACLs not aligned to App Engine egress path
- operators mixed App Engine firewall and external load balancer controls


## Immediate Mitigations

- Change the smallest firewall rule necessary to restore service.
- Validate on one test path before broader policy edits.
- Keep a record of previous rule state for rollback.
- Communicate whether the incident is inbound access control or outbound connectivity.


## Prevention

- Review firewall rule priority and intent regularly.
- Document which services depend on which ingress controls.
- Test source-range-sensitive paths before production cutover.
- Keep platform and backend access controls aligned.


## See Also

- [Playbooks Index](../index.md)
- [Load Balancer Errors](./load-balancer-errors.md)
- [Egress Connectivity](./egress-connectivity.md)
- [Reference: Troubleshooting](../../../reference/troubleshooting.md)

## Sources

- [cloud.google.com/appengine/docs/standard/using-firewalls](https://cloud.google.com/appengine/docs/standard/using-firewalls)
- [cloud.google.com/appengine/docs/standard/understanding-firewalls](https://cloud.google.com/appengine/docs/standard/understanding-firewalls)
- [cloud.google.com/appengine/docs/standard/mapping-custom-domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
- [cloud.google.com/appengine/docs/standard/connecting-vpc](https://cloud.google.com/appengine/docs/standard/connecting-vpc)
- [cloud.google.com/vpc/docs/serverless-vpc-access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
