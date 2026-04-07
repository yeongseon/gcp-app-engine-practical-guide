# GCP App Engine Practical Guide

Comprehensive guide for deploying, operating, and troubleshooting web applications on Google App Engine — from first deployment to production troubleshooting.

## What's Inside

| Section | Description |
|---------|-------------|
| [Start Here](https://yeongseon.github.io/gcp-app-engine-practical-guide/) | Overview, learning paths, and repository map |
| [Platform](https://yeongseon.github.io/gcp-app-engine-practical-guide/platform/) | Standard vs Flexible, request lifecycle, scaling, networking |
| [Best Practices](https://yeongseon.github.io/gcp-app-engine-practical-guide/best-practices/) | Production baseline, security, networking, deployment, scaling, reliability |
| [Language Guides](https://yeongseon.github.io/gcp-app-engine-practical-guide/language-guides/) | Step-by-step tutorials for Python, Node.js, Java, and .NET |
| [Operations](https://yeongseon.github.io/gcp-app-engine-practical-guide/operations/) | Traffic splitting, version management, monitoring, cost optimization |
| [Troubleshooting](https://yeongseon.github.io/gcp-app-engine-practical-guide/troubleshooting/) | 16 playbooks, decision tree, methodology, log source map |
| [Reference](https://yeongseon.github.io/gcp-app-engine-practical-guide/reference/) | gcloud CLI cheatsheet, service limits, environment variables |

## Language Guides

- **Python** (Flask + Gunicorn on Standard/Flexible)
- **Node.js** (Express on Standard/Flexible)
- **Java** (Spring Boot on Standard/Flexible)
- **.NET** (ASP.NET Core on Flexible)

Each guide covers: local development, first deploy, configuration, logging, infrastructure as code, CI/CD, and custom domains.

## Quick Start

```bash
git clone https://github.com/yeongseon/gcp-app-engine-practical-guide.git
pip install mkdocs-material mkdocs-minify-plugin
mkdocs serve
```

Visit `http://127.0.0.1:8000` to browse the documentation locally.

## Reference Applications

- `apps/python/` — Python Flask app with app.yaml
- `apps/nodejs/` — Node.js Express app with app.yaml
- `apps/java/` — Java Spring Boot app with app.yaml
- `apps/dotnet/` — .NET ASP.NET Core app with app.yaml

## Related Projects

| Repository | Description |
|---|---|
| [aws-elastic-beanstalk-practical-guide](https://github.com/yeongseon/aws-elastic-beanstalk-practical-guide) | AWS Elastic Beanstalk practical guide |
| [aws-lambda-practical-guide](https://github.com/yeongseon/aws-lambda-practical-guide) | AWS Lambda practical guide |
| [azure-app-service-practical-guide](https://github.com/yeongseon/azure-app-service-practical-guide) | Azure App Service practical guide |
| [gcp-cloud-functions-practical-guide](https://github.com/yeongseon/gcp-cloud-functions-practical-guide) | GCP Cloud Functions practical guide |

## Disclaimer

This is an independent community project. Not affiliated with or endorsed by Google Cloud.

## License

[MIT](LICENSE)
