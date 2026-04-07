# Language Guides

The language guides translate App Engine platform concepts into runtime-specific deployment tracks.
Each track starts with a local run, reaches a first deployment quickly, and then expands into configuration, observability, automation, and integration recipes.

## What This Section Covers

```mermaid
flowchart TB
A[Language Guides] --> B[Python]
A --> C[Node.js]
A --> D[Java]
A --> E[.NET]
```

## Guide Outcomes

| Track | Primary outcome |
|---|---|
| Python | Flask service on App Engine Standard with practical recipes |
| Node.js | Express deployment track for App Engine |
| Java | Spring Boot deployment track for App Engine |
| .NET | ASP.NET Core deployment track for App Engine |

## How to Read This Section

1. Start with the language you are deploying today.
2. Follow the numbered tutorial pages in order.
3. Use runtime pages as quick-reference material during implementation.
4. Add recipes only when the service actually needs those integrations.

## Python Track

```mermaid
flowchart LR
A[Local run] --> B[First deploy]
B --> C[Configuration]
C --> D[Observability]
D --> E[Automation]
E --> F[Recipes]
```

The Python track is currently the most complete implementation path in this section.
It covers:

- Flask local run patterns
- App Engine Standard deployment
- `app.yaml` configuration
- logging and monitoring
- Terraform and CI/CD
- custom domains and managed SSL
- 14 focused integration recipes plus recipe index

## Selection Guidance

Choose the language guide that matches your deployed runtime, not the language you are most familiar with operationally.
Runtime-specific startup behavior, dependency handling, and packaging rules matter in App Engine.

## Recommended Companion Reading

- [Platform Index](../platform/index.md)
- [How App Engine Works](../platform/how-app-engine-works.md)
- [Standard vs Flexible](../platform/standard-vs-flexible.md)
- [Scaling](../platform/scaling.md)

## Current Best Starting Point

If you are deploying a Flask service, start here:

- [Python Language Guide](./python/index.md)

## See Also

- [Home](../index.md)
- [Start Here: Learning Paths](../start-here/learning-paths.md)
- [Platform Index](../platform/index.md)
- [Python Language Guide](./python/index.md)

## Sources

- [App Engine documentation](https://cloud.google.com/appengine/docs)
- [Choose a language and environment](https://cloud.google.com/appengine/docs/language-landing)
