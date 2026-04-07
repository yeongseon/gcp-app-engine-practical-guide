# Repository Map

This repository is organized as a practical operating guide, not just a set of isolated tutorials.

Use this page to understand where foundational concepts live, where language-specific implementation guidance lives, and where to look when you are troubleshooting production behavior.

## Top-Level Structure

```mermaid
flowchart TB
    A[Repository root] --> B[apps/]
    A --> C[docs/]
    A --> D[mkdocs.yml]
    A --> E[README.md]
    C --> F[start-here/]
    C --> G[platform/]
    C --> H[best-practices/]
    C --> I[language-guides/]
    C --> J[operations/]
    C --> K[troubleshooting/]
    C --> L[reference/]
```

| Path | Purpose |
|---|---|
| `apps/` | Reference applications for Python, Node.js, Java, and .NET |
| `docs/` | MkDocs content for the published guide |
| `mkdocs.yml` | Navigation, theme, plugin, and build configuration |
| `README.md` | Repository entry point for GitHub readers |
| `AGENTS.md` | Repository-specific writing and formatting rules for AI agents |

## The `apps/` Directory

Reference applications show how App Engine configuration and application code fit together.

```text
apps/
├── python/
├── nodejs/
├── java/
└── dotnet/
```

These application folders are useful when you want to compare documentation advice with working examples, especially for:

- `app.yaml` patterns
- runtime-specific startup behavior
- logging integration
- language-specific dependency layout

## The `docs/` Directory

Most readers will spend their time here.

| Directory | Role in the guide |
|---|---|
| `docs/start-here/` | Orientation pages for first-time readers |
| `docs/platform/` | Product mechanics, architecture, and resource model |
| `docs/best-practices/` | Opinionated production guidance derived from platform behavior |
| `docs/language-guides/` | Runtime-specific tutorials and recipes |
| `docs/operations/` | Day-2 tasks such as traffic management and monitoring |
| `docs/troubleshooting/` | Incident-focused diagnosis workflows |
| `docs/reference/` | Quick lookup material |
| `docs/assets/` | Images, icons, and static media |
| `docs/stylesheets/` | Custom CSS |
| `docs/javascripts/` | Small client-side enhancements such as Mermaid zoom |

## How to Read the Repository by Goal

```mermaid
flowchart LR
    A[Goal] --> B{Need}
    B -->|Orientation| C[start-here/]
    B -->|Architecture understanding| D[platform/]
    B -->|Production hardening| E[best-practices/]
    B -->|Implementation steps| F[language-guides/]
    B -->|Operations work| G[operations/]
    B -->|Incident response| H[troubleshooting/]
    B -->|Fast lookup| I[reference/]
```

Examples:

- If you are deciding between Standard and Flexible, start in `docs/platform/`.
- If you already chose an environment and need rollout guidance, jump to `docs/best-practices/`.
- If you need commands or service limits quickly, use `docs/reference/`.
- If the application is already failing in production, start in `docs/troubleshooting/`.

## Navigation Structure in `mkdocs.yml`

`mkdocs.yml` is the source of truth for the published site navigation.

Important behaviors configured there:

- Top-level tabs for major sections.
- `navigation.indexes` support for section landing pages.
- Mermaid support through `pymdownx.superfences`.
- strict build behavior with link validation warnings.

When adding or moving pages, update `mkdocs.yml` so the site structure stays coherent.

## How the Guide Layers Knowledge

The repository is intentionally layered from concept to action.

1. **Start Here** establishes orientation.
2. **Platform** explains what App Engine is doing under the hood.
3. **Best Practices** turns mechanics into operating guidance.
4. **Language Guides** turn guidance into concrete implementation.
5. **Operations** covers recurring production activities.
6. **Troubleshooting** covers failure analysis.
7. **Reference** supports fast recall.

This ordering matters because many operational mistakes come from skipping platform understanding and jumping straight to deployment commands.

## Conventions to Watch Everywhere

Repository-wide documentation rules include:

- Use long CLI flags, for example `gcloud app deploy --project=$PROJECT_ID --version=$VERSION_ID`.
- Use variable placeholders such as `$PROJECT_ID`, `$SERVICE_NAME`, `$VERSION_ID`, and `$REGION`.
- Remove project numbers and other identifiers, replacing them with placeholders like `<project-number>`.
- End every page with `## See Also` followed by `## Sources`.
- Use Google Cloud official documentation links only in `## Sources`.

## Suggested Contributor Workflow

1. Read the relevant platform page before drafting implementation guidance.
2. Keep diagrams focused on resource and request relationships.
3. Prefer examples that teach durable patterns rather than one-off commands.
4. Validate navigation and links with `mkdocs build --strict`.

## Where to Look Next

If you are reading this as a new user, continue with the orientation flow:

1. [Overview](./overview.md)
2. [Learning Paths](./learning-paths.md)
3. [Platform Index](../platform/index.md)

If you are reading as a contributor or maintainer, review:

- `mkdocs.yml` for nav structure
- `AGENTS.md` for formatting rules
- the relevant section directory under `docs/`

!!! tip
    A page should make sense both as part of the reading path and as a standalone operational reference.
    Cross-links matter because many readers land on a single page from search and then need a clear next step.

## See Also

- [Overview](./overview.md)
- [Learning Paths](./learning-paths.md)
- [Platform Index](../platform/index.md)
- [Best Practices Index](../best-practices/index.md)
- [Platform: Resource Relationships](../platform/resource-relationships.md)

## Sources

- [App Engine documentation](https://cloud.google.com/appengine/docs)
