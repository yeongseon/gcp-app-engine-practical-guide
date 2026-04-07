# Java Tutorial 1: Local Run

For modern App Engine Java services, local development should center on Spring Boot and Maven. Use App Engine's local development server only as a compatibility tool when you still maintain older `appengine-web.xml` or WAR-based flows.

## Workflow Overview

```mermaid
flowchart LR
A[Spring Boot code] --> B[mvn spring-boot:run]
B --> C[Local HTTP validation]
C --> D{Need legacy SDK behavior?}
D -->|Yes| E[dev_appserver compatibility test]
D -->|No| F[Proceed to deployable build]
```


## Recommended Local Workflow

| Step | Why it matters |
|---|---|
| `mvn spring-boot:run` | Fast feedback for application code, controllers, and local configuration. |
| `mvn test` | Confirms application wiring and repository behavior before any deploy. |
| `mvn clean package` | Produces the same artifact shape you expect in CI/CD. |
| `dev_appserver.py` only when needed | Useful for legacy compatibility checks, but not the primary loop for Java 11/17/21 gen2 runtimes. |

For second-generation Java runtimes, the platform behavior is closer to “build an artifact, then App Engine runs it” than to the classic local SDK simulation model.



## Example Project Layout

```text
apps/java/
├── pom.xml
├── src/main/java/.../Application.java
├── src/main/resources/application.properties
└── app.yaml
```

A simple local loop looks like this:

```bash
mvn clean test
mvn spring-boot:run
```

If you still maintain a servlet-era deployment model, package the app first and then run the legacy local server:

```bash
mvn clean package
dev_appserver.py target/<artifact-name>.war
```



## Local Configuration Boundaries

- Keep local-only values in `application.properties`, `application-local.properties`, or environment variables loaded by your shell.
- Do not hardcode `$PROJECT_ID`, connection names, or secrets in code.
- Treat `app.yaml` as deployment metadata, not as your only source of configuration.
- Use emulators only when they meaningfully reduce risk; otherwise prefer narrow integration tests against real managed services in a non-production project.



## What to Validate Before Deploying

- The application starts without depending on writable local disk.
- Port binding is controlled by the runtime or Spring Boot configuration rather than a hardcoded assumption.
- Health endpoints return quickly.
- Logs are readable and include request or correlation context where possible.

!!! tip
    Use local run for application correctness and fast feedback.
    Use deployed versions for runtime, IAM, and VPC validation because those behaviors are App Engine environment concerns, not local JVM concerns.


## See Also

- [Java Guide Index](./index.md)
- [First Deploy](./02-first-deploy.md)
- [Configuration](./03-configuration.md)
- [Java Runtime Reference](./java-runtime.md)
- [Platform: Request Lifecycle](../../platform/request-lifecycle.md)

## Sources

- [Java 11/17/21 Standard runtime](https://cloud.google.com/appengine/docs/standard/java-gen2/runtime)
- [Build and deploy a Java app](https://cloud.google.com/appengine/docs/standard/java-gen2/testing-and-deploying-your-app)
