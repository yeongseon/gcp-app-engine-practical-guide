# Java Recipe: Docker Flexible

Choose a Docker-based Flexible deployment when the Java service needs container-level control that the managed Standard runtime does not provide.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Docker image]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| File | Purpose |
|---|---|
| `Dockerfile` | Defines image contents and startup |
| `app.yaml` | Declares Flexible environment metadata |
| Build output | JAR or layered artifact copied into the image |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```dockerfile
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/app.jar /app/app.jar
CMD ["java", "-jar", "/app/app.jar"]
```

## Operational Checklist

- Use Docker only for real runtime requirements, not just familiarity.
- Keep images minimal to reduce build and startup time.
- Expose configuration through environment variables, not baked-in environment-specific files.
- Verify health checks and startup commands before promotion.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- JVM heap settings that ignore the container memory limit, causing the Flexible instance to thrash or exit with `OutOfMemoryError` during startup.
- Multi-stage Maven builds that forget to copy the final layered JAR or runtime dependencies into the last image stage.
- Spring profiles that work locally through IDE defaults but are never activated in the container entrypoint or `app.yaml` environment.
- Health checks that reach the container before the Spring Boot app has finished warming caches, migrations, or class loading.

## Validation Steps

1. Build the Docker image from scratch and confirm the final stage contains only the runtime artifact, not the full Maven toolchain.
2. Start the container with production memory limits and verify JVM heap settings leave headroom for metaspace, threads, and native buffers.
3. Deploy to Flexible and confirm the active Spring profile, port binding, and startup command are logged clearly at boot.
4. Exercise the health check endpoint and one application endpoint after deploy to verify the container stays healthy through warm-up.


## Design Notes

- Keep the Dockerfile multi-stage and deterministic so Maven packaging, runtime image contents, and startup command can be reasoned about separately.
- Size JVM memory from container limits first, then tune the application; Flexible stability depends more on headroom than on maximum heap alone.
- Activate Spring profiles explicitly through environment variables or JVM flags instead of relying on baked-in defaults inside the image.
- Align the container health check path with a lightweight Spring Boot actuator or readiness endpoint that does not depend on expensive downstream calls.

## See Also

- [Java Recipes Index](./index.md)
- [Java Runtime Reference](../java-runtime.md)
- [First Deploy](../02-first-deploy.md)
- [Platform: Standard vs Flexible](../../../platform/standard-vs-flexible.md)
- [Best Practices: Deployment](../../../best-practices/deployment.md)

## Sources

- [Java Flexible runtime](https://cloud.google.com/appengine/docs/flexible/java/runtime)
- [Build custom runtimes for the Flexible environment](https://cloud.google.com/appengine/docs/flexible/custom-runtimes/build)
