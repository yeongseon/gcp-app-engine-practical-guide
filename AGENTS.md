# AGENTS.md

Guidance for AI agents working in this repository.

## Project Overview

**GCP App Engine Practical Guide** — a unified documentation hub and reference applications for deploying and operating web apps on Google App Engine.

- **Live site**: <https://yeongseon.github.io/gcp-app-engine-practical-guide/>
- **Repository**: <https://github.com/yeongseon/gcp-app-engine-practical-guide>

## Repository Structure

```text
.
├── .github/
│   └── workflows/              # GitHub Pages deployment
├── apps/
│   ├── python/                 # Python reference application
│   ├── nodejs/                 # Node.js reference application
│   ├── java/                   # Java reference application
│   └── dotnet/                 # .NET reference application
├── docs/
│   ├── assets/                 # Images, icons
│   ├── best-practices/         # Production patterns and anti-patterns (8 pages)
│   ├── javascripts/            # Mermaid zoom JS
│   ├── language-guides/
│   │   ├── python/             # Python — 7 tutorials + 14 recipes
│   │   ├── nodejs/             # Node.js — 7 tutorials + 14 recipes
│   │   ├── java/               # Java — 7 tutorials + 10 recipes
│   │   └── dotnet/             # .NET — 7 tutorials + 10 recipes
│   ├── operations/             # Day-2 operational execution (10 pages)
│   ├── platform/               # Architecture and design decisions (9 pages)
│   ├── reference/              # CLI cheatsheet, service limits, diagnostics (7 pages)
│   ├── start-here/             # Overview, learning paths, repository map (3 pages)
│   ├── stylesheets/            # Custom CSS
│   └── troubleshooting/        # Troubleshooting hub (55+ pages)
│       ├── cloudwatch/         # Cloud Logging query library (14 pages)
│       ├── first-10-minutes/   # Checklists by symptom category (4 pages)
│       ├── lab-guides/         # Hands-on troubleshooting labs (11 pages)
│       ├── methodology/        # Troubleshooting method, log sources (2 pages)
│       └── playbooks/          # 16 playbooks by category
└── mkdocs.yml                  # MkDocs Material configuration (7-tab nav)
```

## Documentation Conventions

### File Naming

- Tutorial: `XX-topic-name.md` (numbered for sequence)
- All others: `topic-name.md` (kebab-case)

### CLI Command Style

```bash
# ALWAYS use long flags for readability
gcloud app deploy --project=$PROJECT_ID --version=$VERSION_ID

# NEVER use short flags in documentation
gcloud app deploy -v $VERSION_ID  # Don't do this
```

### Variable Naming Convention

| Variable | Description | Example |
|----------|-------------|---------|
| `$PROJECT_ID` | GCP project ID | `my-gae-project` |
| `$SERVICE_NAME` | App Engine service name | `default` |
| `$VERSION_ID` | Version identifier | `v20260407` |
| `$REGION` | GCP region | `us-central1` |
| `$VPC_CONNECTOR` | VPC connector name | `my-vpc-connector` |
| `$CLOUD_SQL_INSTANCE` | Cloud SQL instance connection name | `project:region:instance` |

### PII Removal (Quality Gate)

**CRITICAL**: All CLI output examples MUST have PII removed.

Patterns to mask:

- GCP Project IDs: use `$PROJECT_ID` or `my-project`
- Project Numbers: `<project-number>`
- Service Account emails: `<service-account>@<project-id>.iam.gserviceaccount.com`
- IP addresses: `x.x.x.x` or `10.0.x.x` for private

### Admonition Indentation Rule

For MkDocs admonitions, every line in the body must be indented by **4 spaces**.

### Mermaid Diagrams

All architectural diagrams use Mermaid. Every documentation page should include at least one diagram.

### Nested List Indentation

All nested list items MUST use **4-space indent** (Python-Markdown standard).

### Tail Section Naming

Every document ends with these tail sections (in this order):

| Section | Purpose | Content |
|---|---|---|
| `## See Also` | Internal cross-links within this repository | Links to other pages in this guide |
| `## Sources` | External authoritative references | Links to Google Cloud official documentation (primary) |

- `## See Also` is required on every page.
- `## Sources` is required when external references are cited. Omit if none exist.
- Order is always `## See Also` → `## Sources` (never reversed).
- All content must be based on Google Cloud official documentation with cited sources.

### Source Policy

- **Primary source**: Google Cloud official documentation (cloud.google.com/appengine/docs)
- **No third-party sources**: Blog posts, tutorials, Stack Overflow answers are NOT allowed
- Every factual claim should be traceable to a Google Cloud documentation page

## Build & Preview

```bash
pip install mkdocs-material mkdocs-minify-plugin
mkdocs build --strict
mkdocs serve
```

## Git Commit Style

```text
type: short description
```

Allowed types: `feat`, `fix`, `docs`, `chore`, `refactor`
