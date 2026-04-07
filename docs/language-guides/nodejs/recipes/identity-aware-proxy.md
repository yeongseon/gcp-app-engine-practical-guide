# Recipe: Identity-Aware Proxy

Use this recipe when the App Engine service should be reachable only by authenticated Google identities.

## Architecture

```mermaid
flowchart LR
A[User] --> B[Identity-Aware Proxy]
B --> C[App Engine service]
```

## Express Verification Example

```javascript
import express from 'express';
import { OAuth2Client } from 'google-auth-library';

const app = express();
const client = new OAuth2Client();

app.get('/whoami', async (req, res, next) => {
    try {
        const assertion = req.header('X-Goog-IAP-JWT-Assertion');
        const response = await client.getIapPublicKeys();
        const ticket = await client.verifySignedJwtWithCertsAsync(
            assertion,
            response.pubkeys,
            '/projects/<project-number>/apps/<project-id>',
            ['https://cloud.google.com/iap']
        );
        res.json(ticket.getPayload());
    } catch (error) {
        next(error);
    }
});
```

## Why This Pattern Matters

IAP lets you keep the service internal to authenticated users without building a full custom login layer first.

## Common Uses

- internal admin portals
- support tools for employees
- dashboards that should not be public

## Validation Checklist

- IAP is enabled on the App Engine app
- authorized principals are assigned intentionally
- the app trusts only verified IAP identity data
- unauthenticated users are blocked before reaching the app

## Operational Notes

- log the authenticated principal identifier, not the raw token
- keep admin role checks explicit in application code
- test both allowed and denied access paths

Review access lists with the same rigor as code changes because IAP is part of the production security boundary.

Pair IAP with explicit application authorization for sensitive routes.

That keeps identity verification and business authorization clearly separated.

!!! note
    Keep authorization decisions separate from identity extraction.
    Knowing who the user is does not automatically decide what they can do.


## Failure Modes to Watch

- JWT verification failing because the Node.js app validates the wrong IAP audience string for the current project and App Engine app.
- OIDC public key fetches or token verification paths failing transiently, which can turn an identity check into an availability issue.
- Middleware trusting `X-Goog-Authenticated-User-*` or similar headers without verifying the signed IAP assertion first.
- Local development or non-IAP traffic paths accidentally bypassing authorization logic because the app couples trust to header presence alone.

## Validation Steps

- Call the protected route through IAP as an allowed user and confirm the verified JWT payload matches the expected audience and principal identity.
- Repeat the request as a denied or unauthenticated user so you can confirm the block happens before the Express handler trusts identity data.
- Test one path with a missing or invalid `X-Goog-IAP-JWT-Assertion` header to verify the app rejects forged header-only requests.
- Review logs to ensure the app records the authenticated principal and authorization decision without storing raw tokens or assertions.


## Design Notes

- Separate IAP identity verification from application authorization so route-level access decisions remain explicit in Node.js code.
- Centralize JWT audience validation and key retrieval rather than letting each handler parse IAP assertions differently.
- Trust only data derived from a verified signed assertion, never just the presence of convenience headers.
- Design local development fallbacks carefully so they cannot be confused with trusted production identity paths.

## See Also

- [Secret Manager](./secret-manager.md)
- [Custom Domain](./custom-domain.md)
- [07 Custom Domain and SSL](../07-custom-domain-ssl.md)

## Sources

- [Identity-Aware Proxy documentation](https://cloud.google.com/iap/docs)
- [Securing App Engine applications with IAP](https://cloud.google.com/iap/docs/enabling-app-engine)
