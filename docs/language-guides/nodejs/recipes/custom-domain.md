# Recipe: Custom Domain

Use this recipe for a concise pattern that maps different hostnames to App Engine services.

## Hostname Pattern

```mermaid
flowchart TB
A[www.example.com] --> B[default service]
C[api.example.com] --> D[api service]
E[admin.example.com] --> F[admin service]
```

## Express Example

```javascript
import express from 'express';

const app = express();

app.get('/hostname', (req, res) => {
res.json({
hostname: req.hostname,
service: process.env.GAE_SERVICE,
version: process.env.GAE_VERSION
});
});
```

## Good Uses

- separating API and web traffic by hostname
- isolating admin surfaces behind tighter controls
- making service boundaries visible to users and operators

## Validation Checklist

- each hostname maps to the intended App Engine service
- certificate status is active
- absolute URLs and redirects use the correct hostname

## Practical Naming Pattern

- `www.example.com` for public web traffic
- `api.example.com` for API requests
- `admin.example.com` for staff-only surfaces

## Operational Notes

- keep DNS ownership and App Engine service ownership documented together
- verify hostname-specific redirects after each rollout
- review cookie domain settings when hostnames change

## Deployment Commands

```bash
gcloud app domain-mappings create api.example.com --project=$PROJECT_ID
gcloud app domain-mappings describe api.example.com --project=$PROJECT_ID
```

Use the DNS values returned by the mapping output rather than guessing record targets.

Validate the final hostname from a browser and from a command-line client before declaring the change complete.

Recheck DNS and certificate state after the first production deployment that uses the mapped hostname.

Keep a rollback plan for hostname-specific redirects.

!!! tip
    Hostname-based separation often makes ownership and security boundaries clearer than one large path-based service.


## Failure Modes to Watch

- DNS records using the wrong type or target, such as an apex domain configured as a CNAME when the registrar requires A or ALIAS-style records.
- Managed SSL staying in provisioning longer than expected because DNS has not propagated cleanly or the mapping is still inconsistent.
- Express redirects, absolute URLs, or cookie domains still pointing at the old hostname after the custom domain starts serving traffic.
- Operators validating only browser reachability while missing stale resolver or cache behavior that still sends some clients to the old endpoint.

## Validation Steps

- Confirm the registrar record type matches the hostname shape, then compare the live DNS answer with the exact values returned by `gcloud app domain-mappings describe`.
- Check managed certificate state until it becomes active instead of assuming the first successful mapping command means HTTPS is ready.
- Send requests with the final hostname and verify Express-generated redirects, cookies, and canonical URLs all use the custom domain.
- Test from more than one resolver or network path so cached DNS answers do not hide a bad mapping during rollout.


## Design Notes

- Document domain ownership, DNS management, and App Engine service ownership together so hostname changes do not get split across teams.
- Treat SSL provisioning delay as a rollout phase in its own right and avoid coupling certificate readiness to a last-minute launch window.
- Keep hostname-aware behavior in Express explicit, especially for redirects, session cookies, and generated links.
- Prefer simple hostname-to-service mappings over clever redirect chains that are hard to validate under cache pressure.

## See Also

- [07 Custom Domain and SSL](../07-custom-domain-ssl.md)
- [Cloud Endpoints](./cloud-endpoints.md)
- [Identity-Aware Proxy](./identity-aware-proxy.md)

## Sources

- [Mapping custom domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [Securing custom domains with SSL](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
