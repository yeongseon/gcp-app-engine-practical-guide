# .NET Recipe: VPC Connector

Use private egress when the Flexible service must reach private backends such as Memorystore or internal services. The key is to make the routing path explicit and testable.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Private VPC egress]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Setting | Purpose |
|---|---|
| connector reference | Selects the network path |
| egress mode | Controls whether private ranges only or all traffic uses the connector |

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

- Use private-range routing unless a broader egress policy is truly required.
- Document which dependencies require the connector.
- Validate connector capacity and regional alignment.
- Test private connectivity from a deployed version, not only from local development.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- `app.yaml` can reference the wrong `vpc_access_connector` name or region, leaving the ASP.NET Core service deployed but unable to reach private backends.
- Connector subnet capacity can be too small for scale-out, producing intermittent connection failures that look like random dependency timeouts.
- The wrong `egress_setting` can send only private ranges or all outbound traffic through the connector, surprising downstream latency and firewall behavior.
- Teams often troubleshoot application code first even when the real issue is that the serverless VPC connector path was never attached to the deployed version.

## Validation Steps

- Deploy a fresh `$VERSION_ID` and confirm the rendered `app.yaml` points to the intended `vpc_access_connector` resource in the same region.
- Exercise one private-backend call such as Redis or Cloud SQL and confirm connectivity succeeds only when the connector is attached.
- Review the configured `egress_setting` and verify outbound behavior matches expectations for private-only or all-traffic routing.
- Scale traffic enough to watch for connector saturation signals so subnet and connector sizing problems appear before production load.


## Design Notes

- Treat the connector reference in `app.yaml` as part of the application contract, because private dependency reachability depends on deployment metadata as much as code.
- Document which ASP.NET Core dependencies require private egress so connector removal has an obvious blast radius.
- Choose `egress_setting` intentionally and revisit it whenever new outbound integrations are added.
- Validate connector region, subnet sizing, and downstream firewall assumptions together instead of debugging them as separate concerns.

## See Also

- [.NET Recipes Index](./index.md)
- [Cloud SQL Recipe](./cloud-sql.md)
- [Memorystore Recipe](./memorystore-redis.md)
- [Platform: Networking](../../../platform/networking.md)
- [Best Practices: Networking](../../../best-practices/networking.md)

## Sources

- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
