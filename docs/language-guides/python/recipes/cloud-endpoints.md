# Recipe: Front a Python App Engine API with Cloud Endpoints

Cloud Endpoints can provide OpenAPI-based API management in front of an App Engine service.
Use it when you want documented API contracts, authentication controls, and managed API exposure patterns.

## Good Fit Scenarios

- externally consumed APIs with formal contracts
- internal APIs that need standardized auth and documentation
- teams that want API config reviewed like application code

## Architecture

```mermaid
flowchart LR
A[Client] --> B[Cloud Endpoints]
B --> C[App Engine service]
```

## Minimal OpenAPI Direction

Your API contract typically lives in an OpenAPI document and references the App Engine backend service URL.
Deployment then publishes the API config before or alongside application rollout.

## Design Guidance

- version the OpenAPI document with the service release
- keep backend URLs and auth expectations explicit
- validate breaking API changes as carefully as code changes

## Typical Benefits

| Benefit | Why it matters |
|---|---|
| contract-first API description | reduces undocumented drift |
| managed auth patterns | improves consistency across services |
| separation of API gateway concerns | keeps backend code simpler |

## Operational Guidance

- keep API config versioned with application releases
- treat OpenAPI changes as backward-compatibility decisions, not just documentation edits
- validate auth expectations early in non-production environments

## Validation Checklist

- endpoint service exists in the correct project
- API config matches the intended backend
- requests are authenticated and routed as expected
- logs let you correlate endpoint behavior with App Engine backend behavior

## Verification

```bash
gcloud endpoints services list --project=$PROJECT_ID
```

## Common Failure Modes

- publishing an API config that does not match the deployed backend paths
- treating OpenAPI as an afterthought instead of a release artifact
- debugging only the backend without inspecting endpoint-layer config

## Rollout Tip

Deploy endpoint config changes and backend changes as one reviewed change set when the API contract is affected.
That keeps traffic behavior predictable and makes rollback reasoning easier.

## Scope Reminder

Cloud Endpoints adds API-management structure, but it does not replace good backend logging, versioning, and rollout discipline in App Engine.


## Failure Modes to Watch

- OpenAPI paths, methods, or auth requirements drift from the Flask routes actually deployed behind Endpoints.
- The ESP or ESPv2 container points at the wrong backend service URL or version after a rollout.
- API key validation is enabled in the spec, but callers or test scripts still hit the endpoint without a valid key.
- Backend deadline, CORS, or JWT issuer settings differ between the Endpoints config and the application assumptions.

## Validation Steps

1. Deploy the updated OpenAPI config and confirm the active config ID matches the intended release.
2. Send one request with the required API key or auth token and one without it to confirm gateway enforcement.
3. Hit a representative backend path and verify Endpoints forwards to the correct App Engine service and version.
4. Inspect Endpoints and App Engine logs together to confirm request IDs, auth failures, and backend responses line up.


## Design Notes

- Treat the OpenAPI document as a release artifact that changes in lockstep with backend route and auth updates.
- Keep backend address, issuer, audience, and API key expectations explicit so ESP behavior stays reviewable.
- Decide early whether Endpoints is only documenting the API or actively enforcing auth, quotas, and CORS policy.
- Preserve correlation fields in both gateway and app logs so incidents can be traced across both layers.

## See Also

- [Identity-Aware Proxy](./identity-aware-proxy.md)
- [Custom Domain](./custom-domain.md)
- [CI/CD](../06-ci-cd.md)

## Sources

- [Getting started with Extensible Service Proxy on App Engine](https://cloud.google.com/endpoints/docs/openapi/get-started-app-engine-standard-env)
- [Cloud Endpoints documentation](https://cloud.google.com/endpoints/docs)
