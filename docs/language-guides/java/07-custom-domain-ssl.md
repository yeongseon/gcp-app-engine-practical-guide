# Java Tutorial 7: Custom Domain and SSL

Custom domains are usually the last step before wider production rollout. Treat them as a routing and ownership workflow, not only a DNS task.

## Workflow Overview

```mermaid
flowchart LR
A[Verify domain ownership] --> B[Map domain to App Engine service]
B --> C[Update DNS records]
C --> D[Managed certificate provisioning]
D --> E[Validate HTTPS and routing]
```


## Domain Mapping Sequence

1. Verify ownership of the domain.
2. Create the domain mapping in App Engine.
3. Apply the required DNS records.
4. Wait for Google-managed certificates to provision.
5. Validate HTTPS, redirects, and service routing behavior.

Keep the service and version model in mind: domain mapping targets a service, while version traffic behavior remains controlled separately.



## Operational Considerations

- Certificate provisioning is not always immediate.
- DNS TTL affects how quickly changes are visible.
- Path handling still belongs to the application or platform routing design.
- If you use multiple services, document which hostname maps to which service.



## Validation Checklist

- The domain resolves to the expected App Engine mapping.
- HTTPS is active with a managed certificate.
- Redirect behavior matches your canonical hostname policy.
- Smoke tests confirm the intended service answers on the custom domain.



## Common Mistakes

- Mixing DNS cutover with a risky application rollout.
- Assuming certificate provisioning is complete as soon as records are added.
- Forgetting to test non-root hostnames or subdomain mappings.

!!! tip
    Decouple domain cutover from major code changes when possible.
    If a problem appears, you want to know whether it belongs to DNS, certificate provisioning, or the new application version.



## Runbook Handoff Notes

Document these items before handing the service to an operations team:

- canonical hostname and redirect rules
- owning team for DNS and registrar changes
- expected certificate provisioning window
- fallback plan if the new hostname should stop serving traffic

## Smoke Tests After Cutover

- `https://<custom-domain>/healthz` returns success.
- Static assets and API routes resolve on the mapped hostname.
- Any OAuth, callback, or webhook URLs use the intended hostname.
- Logs show requests arriving on the correct service after cutover.

## See Also

- [Java Guide Index](./index.md)
- [First Deploy](./02-first-deploy.md)
- [CI/CD](./06-ci-cd.md)
- [Platform: Networking](../../platform/networking.md)
- [Troubleshooting: Custom Domain Issues](../../troubleshooting/playbooks/networking/custom-domain-issues.md)

## Sources

- [Mapping custom domains](https://cloud.google.com/appengine/docs/mapping-custom-domains)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
