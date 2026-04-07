# Recipe: Cloud Endpoints

Use this recipe when you want an API gateway layer in front of your App Engine service.

## Architecture

```mermaid
flowchart LR
A[Client] --> B[ESPv2 / Cloud Endpoints]
B --> C[App Engine service]
```

## OpenAPI Example

```yaml
swagger: '2.0'
info:
  title: nodejs-api
  version: 1.0.0
host: api.endpoints.$PROJECT_ID.cloud.goog
schemes:
  - https
paths:
  /orders:
    get:
      operationId: listOrders
      x-google-backend:
        address: https://$SERVICE_NAME-dot-$PROJECT_ID.uc.r.appspot.com
      responses:
        '200':
          description: ok
```

## Express Route Example

```javascript
import express from 'express';

const app = express();

app.get('/orders', (req, res) => {
res.json([{ id: '1001', status: 'shipped' }]);
});
```

## Why Use It

Cloud Endpoints is useful when you need API auth, quotas, monitoring, or a defined OpenAPI edge in front of App Engine.

## Good Fits

- public APIs with a defined contract
- internal APIs that need quota or auth policy
- teams that want OpenAPI-driven gateway configuration

## Validation Checklist

- backend address points at the correct App Engine hostname
- OpenAPI paths match actual Express routes
- auth and quota settings are tested before production clients depend on them

## Operational Note

Review gateway configuration whenever you change hostname strategy, auth policy, or route ownership.

Keep one owner accountable for the OpenAPI contract so backend and gateway changes do not drift apart.

!!! tip
    Keep your Express routes and OpenAPI document in sync.
    Gateway drift is a common cause of API rollout confusion.


## Failure Modes to Watch

- ESPv2 forwarding to the wrong App Engine hostname because `x-google-backend.address` still points at an old service or version.
- OpenAPI paths, methods, or request schemas drifting from the actual Express handlers, which turns valid app behavior into gateway-side 404 or 400 responses.
- API key enforcement failing because the client sends the key in the wrong header or query parameter for the configured security definition.
- Gateway auth or quota policies changing at the edge while the Node.js app appears healthy, which can hide the real source of rejected requests.

## Validation Steps

- Deploy the OpenAPI spec and call one route through the Endpoints hostname and one route directly against the App Engine service to confirm the gateway is the only variable.
- Send a request that should pass validation and another that should fail schema or method validation, then confirm the rejection happens at Endpoints rather than deep in Express.
- Test the configured API key location explicitly by sending the key in the expected header and then in the wrong place.
- Review ESPv2 and application logs together so you can correlate gateway status codes with the backend route that actually executed.


## Design Notes

- Treat the OpenAPI document as the contract boundary and update it in the same change set as the Express route.
- Keep gateway-specific concerns such as API keys, quotas, and request validation out of business logic handlers.
- Route all backend targets through named environment variables or documented service hostnames so ESPv2 configuration stays auditable.
- Log enough request metadata in Node.js to tell whether a failure came from gateway policy, backend code, or both.

## See Also

- [Custom Domain](./custom-domain.md)
- [Identity-Aware Proxy](./identity-aware-proxy.md)
- [07 Custom Domain and SSL](../07-custom-domain-ssl.md)

## Sources

- [Cloud Endpoints documentation](https://cloud.google.com/endpoints/docs)
- [OpenAPI for Endpoints](https://cloud.google.com/endpoints/docs/openapi)
