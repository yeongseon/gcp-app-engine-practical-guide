# Custom Domain and Managed SSL

This page explains how to serve an App Engine Node.js service on your own domain with Google-managed TLS certificates.

Use it after the service is already stable on the default App Engine hostname.

## Domain Mapping Flow

```mermaid
flowchart LR
A[User browser] --> B[Custom domain]
B --> C[Google-managed certificate]
C --> D[App Engine domain mapping]
D --> E[Node.js service]
```

## Typical Setup Sequence

1. Verify your domain in the Google Cloud project.
2. Create or update the domain mapping for the target service.
3. Add the DNS records shown by Google Cloud.
4. Wait for certificate provisioning and DNS propagation.
5. Validate HTTPS on the final hostname.

## Example Service Behavior

```javascript
app.get('/host-info', (req, res) => {
res.json({
host: req.hostname,
protocol: req.protocol,
forwardedProto: req.header('x-forwarded-proto')
});
});
```

This endpoint helps confirm the request is arriving on the expected hostname and HTTPS path.

## CLI Examples

```bash
gcloud domains verify $PROJECT_ID
gcloud app domain-mappings create example.com --project=$PROJECT_ID
gcloud app domain-mappings describe example.com --project=$PROJECT_ID
```

Use the exact DNS records returned by Google Cloud for your mapping.

## HTTPS Behavior

App Engine domain mappings support managed certificates for mapped domains. The certificate becomes usable after ownership verification and DNS alignment complete.

## Multi-Service Design Note

```mermaid
flowchart TB
A[example.com] --> B[default service]
C[api.example.com] --> D[api service]
E[admin.example.com] --> F[admin service]
```

For larger systems, map hostnames to service boundaries instead of forcing every path into one service.

## Validation Checklist

- DNS records match the mapping output exactly
- certificate status becomes active
- HTTP requests redirect or resolve consistently to HTTPS according to your design
- app-generated absolute URLs use the correct host
- cookies and session configuration respect the final domain

## Common Problems

| Problem | What to check |
|---|---|
| Certificate pending too long | DNS records and domain verification |
| Wrong service content on hostname | Mapping target and service name |
| Redirect loops | App-level redirect logic and forwarded proto headers |
| Mixed content warnings | Hard-coded `http://` asset URLs |

!!! note
    Custom domain setup is complete only when DNS, certificate state, and application-generated URLs all agree.
    Do not stop after the mapping command succeeds.

## See Also

- [06 CI/CD](./06-ci-cd.md)
- [03 Configuration](./03-configuration.md)
- [Custom Domain Recipe](./recipes/custom-domain.md)
- [Cloud Endpoints Recipe](./recipes/cloud-endpoints.md)

## Sources

- [Mapping custom domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [Securing custom domains with SSL](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
