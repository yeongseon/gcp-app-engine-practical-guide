# Recipe: Map a Custom Domain to a Python Service

This recipe is the shorter implementation companion to the full custom-domain tutorial.
Use it when the service already works and you only need a clean production hostname.

## Good Fit Scenarios

- moving from the default `appspot.com` hostname to a branded production URL
- separating API and web traffic by hostname
- preparing a service for external users or partners

## Mapping Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Domain mapping]
B --> C[DNS update]
C --> D[Managed SSL]
```

## CLI Example

```bash
gcloud app domain-mappings create api.example.com --project=$PROJECT_ID
gcloud app domain-mappings describe api.example.com --project=$PROJECT_ID
```

## Practical Sequence

1. verify ownership of the domain
2. create the domain mapping
3. publish the requested DNS records
4. wait for managed certificate provisioning
5. validate `https://` access from a browser or curl

## Practical Notes

- verify domain ownership before mapping
- publish DNS exactly as instructed by the mapping output
- confirm HTTPS after certificate provisioning completes

## Validation Checklist

- mapping exists for the correct hostname
- DNS records match the required values
- TLS is active and browsers do not warn
- requests reach the intended App Engine service

## Operational Tip

Keep one documented source of truth for public hostnames.
That prevents drift between DNS, App Engine mappings, certificates, and application-generated links.

## Common Failure Modes

- DNS records published incorrectly or incompletely
- assuming certificate issuance is immediate before DNS becomes visible
- mixing direct App Engine domain mapping with a separate load-balancer entry path without a clear design

## Migration Tip

When moving users from the default `appspot.com` URL to a custom hostname, verify redirects, cookies, and callback URLs before traffic is announced publicly.

## Scope Reminder

Domain mapping changes the public entry point for the service.
Treat it as an application, DNS, and certificate change together rather than as a cosmetic update.

That mindset prevents partial changes where the hostname exists but redirects, TLS, or application links still point somewhere else.


## Failure Modes to Watch

- DNS records are published correctly in one zone or resolver but global propagation is still incomplete when validation begins.
- Managed SSL certificate provisioning takes longer than expected because ownership or DNS validation is not fully satisfied yet.
- An existing domain mapping, load balancer, or redirect rule already claims the hostname and creates conflicting behavior.
- Application redirects, callback URLs, or cookie domains still point at `appspot.com` after the custom hostname goes live.

## Validation Steps

1. Create or review the domain mapping and confirm the hostname is attached to the intended App Engine service.
2. Verify the published DNS records from multiple resolvers so propagation delay is separated from configuration mistakes.
3. Wait for managed certificate status to become active, then test HTTPS directly for both browser and command-line clients.
4. Follow one login, redirect, or callback flow on the custom hostname to confirm cookies and generated URLs use the new domain consistently.


## Design Notes

- Treat DNS, certificate issuance, and application URL generation as one rollout plan rather than separate platform tasks.
- Keep a single documented inventory of public hostnames, owners, and target services to avoid mapping conflicts over time.
- Prefer explicit redirect and canonical-hostname behavior so users and search engines converge on one public entry point.
- Review callback URLs, cookie scope, and external integrations whenever the hostname strategy changes.

## See Also

- [Custom Domain and SSL](../07-custom-domain-ssl.md)
- [Identity-Aware Proxy](./identity-aware-proxy.md)
- [Networking](../../../platform/networking.md)

## Sources

- [Mapping custom domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [Securing custom domains with SSL](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
