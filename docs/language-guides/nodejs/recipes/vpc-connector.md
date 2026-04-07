# Recipe: VPC Connector

Use this recipe when the App Engine service must reach private IP resources such as Memorystore, internal APIs, or private Cloud SQL paths.

## Architecture

```mermaid
flowchart LR
A[App Engine service] --> B[Serverless VPC Access connector]
B --> C[Private backend]
```

## `app.yaml` Example

```yaml
vpc_access_connector:
  name: projects/$PROJECT_ID/locations/$REGION/connectors/$VPC_CONNECTOR

env_variables:
  PRIVATE_API_BASE_URL: http://10.0.x.x
```

## Express Example

```javascript
import express from 'express';

const app = express();

app.get('/private-backend-check', async (req, res, next) => {
try {
const response = await fetch(`${process.env.PRIVATE_API_BASE_URL}/healthz`);
const body = await response.text();
res.json({ status: response.status, body });
} catch (error) {
next(error);
}
});
```

## Design Notes

- add the connector only when private egress is required
- keep backend timeouts visible in logs
- test reachability after each network change

## Validation Checklist

- connector name uses the correct project and region
- backend private IP range is reachable
- latency and error logs show expected behavior after attach
- unnecessary internet egress is not routed through the connector accidentally

## Typical Targets

- private APIs on Compute Engine or GKE
- Memorystore instances
- internal databases reachable only on private IP

## Operational Note

Keep the connector close to the backends it serves and review egress cost and latency when traffic volume grows.

Measure before and after attaching the connector so networking changes are observable instead of assumed.

Remove unused connectors to reduce configuration sprawl and confusion.

Document which services depend on each connector before changing network policy.

That makes incident triage faster when private backends become unreachable.


## Failure Modes to Watch

- The connector attached successfully but the egress mode is wrong, so `all-traffic` captures internet-bound calls that were meant to stay public or `private-ranges-only` misses a needed destination.
- The connector IP range overlapping existing subnet space, which causes confusing routing failures long after the initial setup looked valid.
- App Engine and the connector living in the wrong region pairing, which adds latency or blocks private backend reachability outright.
- Teams assuming the connector alone guarantees backend access even though firewall rules, routes, or DNS still point somewhere else.

## Validation Steps

- Test one private backend call and one normal internet-bound call so the configured egress mode is verified, not inferred.
- Confirm the connector name, region, and IP range match the intended network design before debugging application code.
- Review request logs for latency and destination errors after attachment to spot routing regressions introduced by the connector.
- Validate that dependent services such as Redis or private APIs become reachable only through the connector path you documented.

## See Also

- [Memorystore Redis](./memorystore-redis.md)
- [Cloud SQL](./cloud-sql.md)
- [03 Configuration](../03-configuration.md)

## Sources

- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
- [Connecting App Engine to a VPC network](https://cloud.google.com/appengine/docs/standard/connecting-vpc)
