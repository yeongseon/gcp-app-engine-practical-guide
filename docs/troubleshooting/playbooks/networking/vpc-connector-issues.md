# VPC Connector Issues

Use this playbook when App Engine cannot reach private backends over Serverless VPC Access or when egress behavior does not match the configured connector path.

```mermaid
flowchart LR
    A[VPC Connector Issues] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Assuming every timeout is a connector outage rather than backend ACL or identity drift.
- Checking only the connector object while ignoring egress settings in the service config.
- Treating public and private destination failures as the same incident.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Wrong or missing connector attachment | service config and expected connector do not match | traffic succeeds after the correct connector is attached |
| Wrong egress mode | only private or all outbound traffic is unexpectedly routed | changing the egress setting aligns behavior with design |
| Backend route or firewall issue | connector exists but the target still does not accept the traffic | backend route or firewall fix restores connectivity |
| Region or service mismatch | connector is healthy but not appropriate for the deployed service location or path | correct regional design removes the issue |

## What to Check First

- Describe the affected version and confirm the attached connector name and egress mode.
- Describe the connector in `$REGION` and verify it is ready to carry traffic.
- Look for connector saturation, route mismatch, or private-backend refusal signals.
- Compare the failing service with any known-good service that uses the same connector path.


```bash
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud compute networks vpc-access connectors list --region=$REGION --project=$PROJECT_ID
gcloud compute networks vpc-access connectors describe $CONNECTOR_NAME --region=$REGION --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (textPayload:"timeout" OR textPayload:"connection refused" OR textPayload:"connector")' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- service config showing connector and egress
- connector status and region
- application timeout logs
- backend route or firewall configuration
- version history if the connector setting changed recently


| Evidence | Why it matters |
|---|---|
| connector status and regional placement | proves whether the expected Serverless VPC Access path is healthy and aligned |
| effective egress mode on the version | shows whether only private ranges or all outbound traffic should use the connector |
| connector throughput or timeout symptoms | reveals saturation or transport failure before the backend responds |
| private-backend reachability evidence | distinguishes connector issues from subnet, route, or firewall rejection |

## Validation and Disproof by Hypothesis

- **Wrong or missing connector attachment**: validate with service config and expected connector do not match; disprove when traffic succeeds after the correct connector is attached.
- **Wrong egress mode**: validate with only private or all outbound traffic is unexpectedly routed; disprove when changing the egress setting aligns behavior with design.
- **Backend route or firewall issue**: validate with connector exists but the target still does not accept the traffic; disprove when backend route or firewall fix restores connectivity.
- **Region or service mismatch**: validate with connector is healthy but not appropriate for the deployed service location or path; disprove when correct regional design removes the issue.


## Likely Root Cause Patterns

- wrong connector name or region in configuration
- egress mode routes traffic differently than operators expect
- private backend does not allow the connector path
- deployment drift between services or versions


## Immediate Mitigations

- Rollback to a known-good service config if the connector change was recent.
- Attach the correct connector and revalidate with a narrow test path.
- Work with the backend owner to confirm ACL and route acceptance.
- Reduce live dependency on the failing private path if a fallback exists.


## Prevention

- Document which services require which connectors and why.
- Keep connector configuration under versioned review.
- Test private egress paths in pre-production after any network change.
- Separate public and private egress validation in operational checklists.


## See Also

- [Playbooks Index](../index.md)
- [Egress Connectivity](./egress-connectivity.md)
- [Lab Guide: VPC Connector Issues](../../lab-guides/vpc-connector-issues.md)
- [Python VPC Connector Recipe](../../../language-guides/python/recipes/vpc-connector.md)

## Sources

- [cloud.google.com/appengine/docs/standard/mapping-custom-domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
- [cloud.google.com/appengine/docs/standard/connecting-vpc](https://cloud.google.com/appengine/docs/standard/connecting-vpc)
- [cloud.google.com/vpc/docs/serverless-vpc-access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
- [cloud.google.com/appengine/docs/standard/using-firewalls](https://cloud.google.com/appengine/docs/standard/using-firewalls)
