# Lab Guide Catalog

Use these labs to rehearse the most common App Engine incident patterns in a reversible environment. Each lab pairs with a playbook so teams can practice both diagnosis and validation.

```mermaid
flowchart TD
    A[Hands-on practice] --> B[Deployment and availability labs]
    A --> C[Performance labs]
    A --> D[Networking labs]
```

## Deployment and Availability Labs

- [Deploy Fails](./deploy-fails.md)
- [Instance Restart Loop](./instance-restart-loop.md)
- [Health Check Failure](./health-check-failure.md)
- [Traffic Split Issues](./traffic-split-issues.md)

## Performance Labs

- [High Latency](./high-latency.md)
- [Memory Exhaustion](./memory-exhaustion.md)
- [Cold Start Latency](./cold-start-latency.md)

## Networking Labs

- [VPC Connector Issues](./vpc-connector-issues.md)
- [Custom Domain SSL](./custom-domain-ssl.md)
- [Egress Connectivity](./egress-connectivity.md)

## See Also

- [Troubleshooting Hub](../index.md)
- [Playbook Catalog](../playbooks/index.md)
- [Cloud Logging Query Library](../cloud-logging/index.md)
- [Troubleshooting Method](../methodology/troubleshooting-method.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
