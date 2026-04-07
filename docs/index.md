# GCP App Engine Practical Guide

Comprehensive, practical documentation for deploying, operating, and troubleshooting web applications on Google App Engine.

This site is organized as a learning and operations guide so you can move from fundamentals to production troubleshooting with clear, repeatable workflows.

<div class="grid cards" markdown>

-   :material-rocket-launch:{ .lg .middle } **New to App Engine?**

    ---

    Start with platform fundamentals and deploy your first app in under 30 minutes.

    [:octicons-arrow-right-24: Start Here](start-here/overview.md)

-   :material-server:{ .lg .middle } **Running Production Apps?**

    ---

    Apply battle-tested patterns for security, scaling, deployment, and reliability.

    [:octicons-arrow-right-24: Best Practices](best-practices/index.md)

-   :material-fire:{ .lg .middle } **Something Broke?**

    ---

    Follow hypothesis-driven playbooks to diagnose and resolve deployment, performance, and networking issues.

    [:octicons-arrow-right-24: Troubleshooting](troubleshooting/index.md)

</div>

## Navigate the Guide

| Section | Purpose |
|---|---|
| [Start Here](start-here/overview.md) | Orientation, learning paths, and repository map. |
| [Platform](platform/index.md) | Understand App Engine architecture, Standard vs Flexible, scaling, and networking. |
| [Best Practices](best-practices/index.md) | Apply production patterns for security, networking, deployment, scaling, and reliability. |
| [Language Guides](language-guides/index.md) | Step-by-step tutorials and recipes for Python, Node.js, Java, and .NET. |
| [Operations](operations/index.md) | Run day-2 workflows for traffic control, scaling, monitoring, security, and migration. |
| [Troubleshooting](troubleshooting/index.md) | Hypothesis-driven playbooks, decision trees, Cloud Logging queries, and hands-on labs. |
| [Reference](reference/index.md) | Use fast lookup pages for commands, variables, limits, logging, and diagnostics. |

For orientation and study order, start with [Start Here](start-here/overview.md).

## Learning Flow

```mermaid
flowchart LR
    A[Start Here] --> B[Platform]
    B --> C[Best Practices]
    C --> D[Language Guides]
    D --> E[Operations]
    E --> F[Troubleshooting]
    F --> G[Reference]
```

## Scope and Disclaimer

This is an independent community project. Not affiliated with or endorsed by Google Cloud.

Primary product reference: [App Engine Documentation](https://cloud.google.com/appengine/docs)

## See Also

- [Overview](start-here/overview.md) — what App Engine is and when to use it
- [Learning Paths](start-here/learning-paths.md) — recommended study orders by role
- [Repository Map](start-here/repository-map.md) — file-level map of this guide

## Sources

- [App Engine Documentation](https://cloud.google.com/appengine/docs)
- [App Engine Standard Environment](https://cloud.google.com/appengine/docs/standard)
- [App Engine Flexible Environment](https://cloud.google.com/appengine/docs/flexible)
