# Java Tutorial 3: Configuration

Java on App Engine spans both modern `app.yaml`-driven deployment and legacy `appengine-web.xml` deployment metadata. Understanding which model you are using prevents a large class of startup and routing issues.

## Workflow Overview

```mermaid
flowchart TD
A[Choose Java deployment model] --> B{Modern gen2 runtime?}
B -->|Yes| C[Use app.yaml plus build config]
B -->|No, legacy servlet app| D[Use appengine-web.xml compatible flow]
C --> E[Runtime env vars and entrypoint]
D --> F[Legacy service settings and handlers]
```


## Prefer `app.yaml` for Modern Java Runtimes

For Java 11, 17, and 21 deployments, `app.yaml` is the main runtime configuration file.

Typical concerns include:

- runtime version selection
- service name
- environment variables
- scaling options
- entrypoint overrides when you do not want the default startup behavior

Example shape:

```yaml
runtime: java17
service: $SERVICE_NAME
env_variables:
  SPRING_PROFILES_ACTIVE: prod
  GOOGLE_CLOUD_PROJECT: $PROJECT_ID
```



## Where `appengine-web.xml` Still Fits

`appengine-web.xml` is associated with older Java servlet deployment models. It matters when you maintain or migrate older applications, but it should not be your default starting point for new Spring Boot services on Java gen2.

Keep the distinction clear:

| File | Best fit |
|---|---|
| `app.yaml` | New Java 11/17/21 App Engine deployments |
| `appengine-web.xml` | Legacy servlet-era applications and migration scenarios |



## Configuration Rules That Age Well

- Put deploy-time metadata in `app.yaml`.
- Put app defaults in Spring configuration files.
- Put secrets in Secret Manager.
- Put environment-specific values in environment variables or centralized config, not in the artifact.
- Keep startup commands explicit if you need behavior different from the runtime defaults.



## Validation Checklist

- The selected runtime matches the artifact you actually build.
- The service starts without requiring undeclared environment variables.
- Scaling settings match the service latency target.
- Migration-era files do not conflict with the current deployment model.

!!! tip
    Configuration is where most accidental coupling appears. Keep runtime metadata, application properties, and secrets in separate layers so rollback and promotion remain predictable.


## See Also

- [Java Guide Index](./index.md)
- [Local Run](./01-local-run.md)
- [Java Runtime Reference](./java-runtime.md)
- [Secret Manager Recipe](./recipes/secret-manager.md)
- [Platform: Scaling](../../platform/scaling.md)

## Sources

- [Java 11/17/21 Standard runtime](https://cloud.google.com/appengine/docs/standard/java-gen2/runtime)
- [Java Flexible runtime](https://cloud.google.com/appengine/docs/flexible/java/runtime)
