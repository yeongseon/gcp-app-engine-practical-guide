# Use a Custom Domain and Managed SSL with App Engine

App Engine can map a custom domain to your service and provision Google-managed SSL automatically.
For most Python services, the simplest production setup is domain mapping first, DNS validation second, and managed TLS verification last.

## Domain Mapping Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Domain mapping]
B --> C[DNS record update]
C --> D[Managed certificate provisioning]
D --> E[HTTPS on custom domain]
```

## Prerequisites

- A working App Engine service deployed in `$PROJECT_ID`.
- Ownership of the target domain verified in Google Cloud.
- Access to update authoritative DNS records.

## Steps

1. Open the custom domain mapping workflow in App Engine or use the CLI.
2. Map the domain or subdomain to the target service.
3. Publish the required DNS records.
4. Wait for domain visibility and managed certificate provisioning.
5. Test `https://` access on the mapped hostname.

CLI-oriented workflow:

```bash
gcloud app domain-mappings create example.com --project=$PROJECT_ID
gcloud app domain-mappings describe example.com --project=$PROJECT_ID
```

## What Managed SSL Does

- provisions certificates after domain mapping and DNS validation
- renews certificates automatically
- revokes certificates when mappings are removed

In the direct App Engine domain-mapping model, this is the easiest way to get production TLS without running your own certificate lifecycle.

## Operational Notes

| Topic | Guidance |
|---|---|
| DNS propagation | Certificate provisioning depends on visible DNS records |
| wildcard domains | Google-managed certificates for App Engine mappings do not support every wildcard case |
| load balancers | If App Engine sits behind Cloud Load Balancing, map the domain at the load balancer instead |
| ingress control | Restrict direct App Engine ingress if the load balancer should be the only public entry |

## Verification

```bash
gcloud app domain-mappings list --project=$PROJECT_ID
gcloud app domain-mappings describe example.com --project=$PROJECT_ID
```

Validate all of the following:

- the domain mapping points at the intended service
- DNS records match the required target records
- HTTPS succeeds without browser warnings
- managed SSL status appears healthy in App Engine settings

## Troubleshooting Clues

- certificate still pending: DNS is usually not fully visible yet
- unexpected direct App Engine URL still reachable: ingress strategy may need tightening
- multiple front doors: map the domain consistently at one edge layer

## See Also

- [First Deploy](./02-first-deploy.md)
- [Custom Domain Recipe](./recipes/custom-domain.md)
- [Networking](../../platform/networking.md)

## Sources

- [Mapping custom domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [Securing custom domains with SSL](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
- [gcloud app domain-mappings](https://cloud.google.com/sdk/gcloud/reference/app/domain-mappings)
