# Recipe: Reach Private Resources with a VPC Connector

Use Serverless VPC Access when an App Engine Standard service must reach private IP resources such as Memorystore, internal services, or databases exposed only inside a VPC.

## When This Recipe Fits

Choose a connector when the service must call:

- Redis or other private IP caches
- internal HTTP services in the VPC
- private Cloud SQL or self-managed database endpoints

## Connectivity Flow

```mermaid
flowchart LR
A[App Engine standard service] --> B[Serverless VPC Access connector]
B --> C[VPC network]
C --> D[Private backend]
```

## app.yaml Pattern

```yaml
vpc_access_connector:
  name: projects/$PROJECT_ID/locations/$REGION/connectors/$VPC_CONNECTOR
```

## Network Planning Notes

The connector is shared infrastructure.
Treat its region, throughput, and subnet planning as production network decisions rather than application-only settings.

## Design Guidance

- create the connector in the same region as the service where possible
- size the connector for expected throughput
- use it only when private connectivity is required because it adds network-path complexity

## Validation Checklist

- connector exists and is healthy
- region selection matches the App Engine service deployment model
- target private resources are reachable through the connector path
- logs distinguish connector-related failures from application logic errors

## Typical Targets

| Backend | Why the connector is needed |
|---|---|
| Memorystore | private IP-only access |
| internal HTTP service | VPC-only address space |
| private database endpoint | keeps traffic off public ingress |

## Verification

```bash
gcloud compute networks vpc-access connectors list --region=$REGION --project=$PROJECT_ID
```

## Common Failure Modes

- wrong connector name or region in `app.yaml`
- assuming all egress automatically uses the connector without validating configuration
- using a connector when public managed-service access would be simpler and sufficient

## Operational Tip

Add connector configuration to service design docs so networking ownership is clear during incidents and capacity planning.


## Failure Modes to Watch

- The connector subnet range is too small, leaving insufficient addresses as serverless traffic scales out.
- Connector throughput or instance limits are undersized, causing private egress latency and dropped connections under load.
- Egress settings route more traffic through the connector than intended and create conflicts with public service access paths.
- The connector region or network does not match the private backend placement, so connectivity fails despite correct app code.

## Validation Steps

1. Confirm the configured connector name, region, and network match the App Engine service and target private backend.
2. Test one real private dependency through the connector and one public dependency to verify egress routing behaves as intended.
3. Review connector health, subnet sizing, and throughput settings before load so scale-out does not exhaust the shared path.
4. Inspect logs for connection timeout or route errors to separate application failures from connector misconfiguration quickly.


## Design Notes

- Treat the connector as shared network infrastructure with its own capacity plan, not just one line in `app.yaml`.
- Keep subnet sizing, throughput tier, and egress mode explicit because those settings determine future scale behavior.
- Use connectors only for resources that truly require private routing so the network path stays understandable.
- Document which dependencies rely on the connector so incident response can quickly assess blast radius.

## See Also

- [Memorystore Redis](./memorystore-redis.md)
- [Cloud SQL](./cloud-sql.md)
- [Networking](../../../platform/networking.md)

## Sources

- [Connecting to a VPC network](https://cloud.google.com/appengine/docs/standard/connecting-vpc)
- [Connect to a VPC network](https://cloud.google.com/vpc/docs/configure-serverless-vpc-access)
