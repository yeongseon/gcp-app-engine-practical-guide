# .NET Tutorial 7: Custom Domain and SSL

Custom domains for .NET services on App Engine Flexible follow the same App Engine mapping model as other runtimes, but you should plan them alongside service routing and rollout strategy, not as an isolated DNS task.

## Workflow Overview

```mermaid
flowchart LR
A[Verify ownership] --> B[Create domain mapping]
B --> C[Add DNS records]
C --> D[Managed certificate provisioning]
D --> E[Validate HTTPS and service response]
```


## Recommended Sequence

- verify the domain
- create the App Engine mapping
- update DNS
- wait for certificate provisioning
- test hostname, redirects, and health endpoints

Domain mapping targets the service boundary. Traffic shifting between versions still happens through the App Engine version model.



## What to Test

- HTTPS certificate status
- canonical redirect behavior
- expected response headers
- version health behind the mapped hostname
- any internal links or callback URLs that depend on the custom domain



## Failure Patterns

- certificate not fully provisioned yet
- stale DNS records
- hostname mapped to the wrong service
- application-level redirect loops



## Operational Advice

Schedule domain cutover independently from major runtime or dependency changes whenever possible.

!!! note
    If a custom-domain deployment fails, isolate whether the problem belongs to DNS, certificate state, App Engine mapping, or the application itself.
    That separation is what makes rollback and troubleshooting quick.



## Runbook Handoff Notes

Capture these details in the service runbook:

- canonical hostname and redirect policy
- DNS owner and approval path
- expected certificate provisioning delay
- rollback plan if traffic must return to the default hostname

## Smoke Tests After Cutover

- `https://<custom-domain>/healthz` returns success.
- Application redirects behave as expected.
- Cookies, callback URLs, and webhook endpoints still work with the new hostname.
- Logs confirm traffic is reaching the intended App Engine service.

## See Also

- [.NET Guide Index](./index.md)
- [First Deploy](./02-first-deploy.md)
- [CI/CD](./06-ci-cd.md)
- [Platform: Networking](../../platform/networking.md)
- [Troubleshooting: Custom Domain Issues](../../troubleshooting/playbooks/networking/custom-domain-issues.md)

## Sources

- [Mapping custom domains](https://cloud.google.com/appengine/docs/mapping-custom-domains)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
