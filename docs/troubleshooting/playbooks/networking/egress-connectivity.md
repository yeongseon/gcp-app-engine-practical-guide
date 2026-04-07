# Egress Connectivity

Use this playbook when outbound calls from App Engine fail, time out, or reach the wrong network path.

```mermaid
flowchart LR
    A[Egress Connectivity] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Calling the issue a general Internet outage without classifying the destination.
- Assuming connector presence alone proves the egress path is correct.
- Investigating App Engine first when the destination is rate-limiting or unreachable independently.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Destination service is unhealthy | timeouts affect multiple callers and versions | destination-side health evidence explains the failures |
| Wrong egress path configuration | public and private destinations behave differently than expected | service config aligns after egress correction |
| Firewall or ACL denies outbound path | connector and route exist but the target still blocks traffic | ACL change or allowed source update restores access |
| Version-specific client regression | only the latest version fails due to changed endpoint, TLS, or timeout settings | stable version succeeds against the same destination |

## What to Check First

- Classify the failing destination as public Internet, private RFC1918 address space, or Google-managed service.
- Verify whether the affected version is configured to use a VPC connector and the expected egress mode.
- Pull timeout, handshake, and name-resolution errors from application logs.
- Confirm whether the issue is isolated to one version or all callers of the same dependency.


```bash
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (textPayload:"timeout" OR textPayload:"TLS" OR textPayload:"SSL" OR textPayload:"connection refused" OR textPayload:"no route to host")' --project=$PROJECT_ID --limit=50
gcloud compute networks vpc-access connectors list --region=$REGION --project=$PROJECT_ID
```

## Evidence to Collect

- application timeout and handshake logs
- destination health evidence
- service config for egress path
- connector status when private routing is required
- version comparison of outbound client behavior


| Evidence | Why it matters |
|---|---|
| outbound timeout and TLS failures | shows the concrete network failure mode seen by the app |
| configured egress path and connector state | confirms whether traffic should leave through the expected network path |
| destination reachability by dependency type | separates private-path failures from general Internet reachability issues |
| version comparison of outbound behavior | reveals whether a client or config regression was introduced in one release |

## Validation and Disproof by Hypothesis

- **Destination service is unhealthy**: validate with timeouts affect multiple callers and versions; disprove when destination-side health evidence explains the failures.
- **Wrong egress path configuration**: validate with public and private destinations behave differently than expected; disprove when service config aligns after egress correction.
- **Firewall or ACL denies outbound path**: validate with connector and route exist but the target still blocks traffic; disprove when acl change or allowed source update restores access.
- **Version-specific client regression**: validate with only the latest version fails due to changed endpoint, tls, or timeout settings; disprove when stable version succeeds against the same destination.


## Likely Root Cause Patterns

- destination outage or quota issue
- wrong endpoint or certificate trust assumptions after deploy
- private destination requires connector path that is not configured
- firewall or ACL denies the effective egress source


## Immediate Mitigations

- Rollback endpoint or client regressions that started with the latest version.
- Switch to a stable dependency path or cached fallback if available.
- Correct the egress path before changing backend ACLs broadly.
- Limit outbound retries if they amplify pressure during the incident.


## Prevention

- Separate public and private egress requirements in service design.
- Track dependency timeout budgets explicitly.
- Test outbound dependencies during rollout validation.
- Document destination ownership and failure modes.


## See Also

- [Playbooks Index](../index.md)
- [VPC Connector Issues](./vpc-connector-issues.md)
- [Runtime Exceptions Query](../../cloud-logging/application/runtime-exceptions.md)
- [Lab Guide: Egress Connectivity](../../lab-guides/egress-connectivity.md)

## Sources

- [cloud.google.com/appengine/docs/standard/egress-settings](https://cloud.google.com/appengine/docs/standard/egress-settings)
- [cloud.google.com/appengine/docs/standard/mapping-custom-domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
- [cloud.google.com/appengine/docs/standard/connecting-vpc](https://cloud.google.com/appengine/docs/standard/connecting-vpc)
- [cloud.google.com/vpc/docs/serverless-vpc-access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
- [cloud.google.com/appengine/docs/standard/using-firewalls](https://cloud.google.com/appengine/docs/standard/using-firewalls)
