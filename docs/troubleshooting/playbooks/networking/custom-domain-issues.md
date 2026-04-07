# Custom Domain Issues

Use this playbook when a mapped custom domain does not route correctly, HTTPS is not healthy, or a hostname serves the wrong App Engine service.
Most failures belong to one of three layers: domain ownership and mapping, DNS visibility, or certificate state.

## Diagnostic Flow

```mermaid
flowchart TD
    A[Custom domain problem] --> B{What failed?}
    B -->|DNS resolution| C[Check DNS records]
    B -->|TLS warning| D[Check certificate state]
    B -->|Wrong app response| E[Check domain mapping target]
    C --> F[Verify domain mapping]
    D --> F
    E --> F
```

## Immediate Checks

- confirm the hostname is mapped in App Engine
- confirm DNS records match the mapping guidance
- confirm certificate provisioning has completed
- confirm the hostname points at the intended service boundary

## Typical Symptoms and Causes

| Symptom | Likely cause |
|---|---|
| certificate pending too long | DNS not visible or incorrect |
| browser security warning | TLS not provisioned or wrong cert path |
| wrong service response | hostname mapped to the wrong service |
| intermittent behavior after cutover | stale DNS propagation or mixed front-door design |

## Commands

```bash
gcloud app domain-mappings list --project=$PROJECT_ID
gcloud app domain-mappings describe api.example.com --project=$PROJECT_ID
```

## Mitigation Strategy

1. Fix DNS first if the hostname is not visible correctly.
2. Wait for certificate state to update after DNS changes.
3. Correct the mapping target if the wrong service responds.
4. Keep one documented public entry path to avoid split behavior.

## See Also

- [Troubleshooting Index](../../index.md)
- [Python Custom Domain Tutorial](../../../language-guides/python/07-custom-domain-ssl.md)
- [Python Custom Domain Recipe](../../../language-guides/python/recipes/custom-domain.md)

## Sources

- [Mapping custom domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [Securing custom domains with SSL](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
