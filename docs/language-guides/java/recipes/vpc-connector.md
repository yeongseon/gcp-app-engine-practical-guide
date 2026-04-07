# Java Recipe: VPC Connector

Use a Serverless VPC Access connector when the Java service must reach private IP targets such as Memorystore, private Cloud SQL, or internal services in your VPC.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[VPC connector]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Setting | Purpose |
|---|---|
| `vpc_access_connector.name` in `app.yaml` | Selects the connector |
| `egress_setting` | Limits whether all traffic or only private ranges go through the connector |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```yaml
vpc_access_connector:
  name: projects/$PROJECT_ID/locations/$REGION/connectors/$VPC_CONNECTOR
  egress_setting: private-ranges-only
```

## Operational Checklist

- Use `private-ranges-only` unless you intentionally want all egress routed through the connector.
- Capacity-plan connectors for expected instance and connection growth.
- Document which dependencies break if the connector is missing.
- Validate connector region alignment with the App Engine service and backend.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Connector settings defined for one deployment style while the Java service expects the corresponding `appengine-web.xml` or `app.yaml` wiring in another.
- `egress_setting` misconfigured to `all-traffic`, unexpectedly routing public API calls through the connector and changing latency or firewall behavior.
- Private backend dependencies reachable from the VPC but blocked by a health check path that still depends on those backends during startup.
- Region or subnet mismatches that make the connector healthy in Google Cloud but ineffective for the specific private service the Spring Boot app needs.

## Validation Steps

1. Deploy with the intended connector reference and verify the application can reach one private dependency without changing unrelated public egress.
2. Confirm the configured `egress_setting` matches design intent by testing both a private IP target and a normal public HTTPS target.
3. Exercise the health check path used by the Java service and ensure it stays lightweight even when private backends are degraded.
4. Inspect logs and deployment metadata to confirm connector region, target dependency, and failure symptoms are documented together for rollback decisions.


## Design Notes

- Treat the VPC connector as shared infrastructure with application-specific consequences; document exactly which Spring Boot dependencies require it.
- Keep egress policy narrow by default so only private destinations use the connector unless compliance requirements say otherwise.
- Design health and readiness endpoints to prove the app is running without making every deployment depend on all private backends.
- Keep deployment descriptors and runbooks aligned so connector name, region, and expected private routes are easy to audit during incidents.

## See Also

- [Java Recipes Index](./index.md)
- [Memorystore Recipe](./memorystore-redis.md)
- [Cloud SQL Recipe](./cloud-sql.md)
- [Platform: Networking](../../../platform/networking.md)
- [Best Practices: Networking](../../../best-practices/networking.md)

## Sources

- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
