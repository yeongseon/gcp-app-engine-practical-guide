# Java Runtime Reference

Use this page when you need to choose a Java runtime version, decide whether to keep the default startup behavior, or understand when a Flexible deployment should replace a Standard one.

## Workflow Overview

```mermaid
flowchart TD
A[Need Java on App Engine] --> B{Managed runtime enough?}
B -->|Yes| C[Standard Java 11/17/21]
B -->|Need container control| D[Flexible Java runtime]
C --> E[Default buildpack or runtime startup]
D --> F[Custom Docker or entrypoint]
```


## Runtime Selection

| Runtime | Typical use |
|---|---|
| Java 11 | Mature LTS baseline for many existing services |
| Java 17 | Strong default for current Spring Boot deployments |
| Java 21 | Newer LTS option when your framework and dependency stack are ready |

Prefer the newest runtime your application, framework, and team support model can adopt without surprise dependency issues.



## Standard Runtime Behavior

Standard Java gen2 focuses on managed runtime execution.

Main implications:

- deploy with `app.yaml`
- package a JAR or other supported artifact cleanly
- let the runtime choose the default startup path unless you have a reason to override it
- keep filesystem assumptions minimal



## Flexible Runtime Behavior

Choose Flexible when you need:

- custom container packaging
- OS-level dependencies
- runtime behavior that does not fit Standard cleanly
- a Dockerfile-driven deployment path

In Flexible, startup behavior is more container-centric, so entrypoint and image contents matter much more.



## Maven, Gradle, and Entrypoint Guidance

- Maven is the simplest documented path for many teams and aligns well with Spring Boot packaging.
- Gradle is fully viable when your existing build uses it consistently.
- Override `entrypoint` only when the default startup path is insufficient or you need custom JVM arguments.
- Keep build-time concerns in the build tool and serving-time concerns in `app.yaml` or the container.

!!! note
    Runtime selection is a platform decision, not a cosmetic one.
    It changes startup, troubleshooting, and operational responsibility.



## Upgrade Planning Checklist

- Verify framework compatibility before changing the Java major version.
- Align local JDK, CI build image, and App Engine runtime choice.
- Test startup flags and memory settings under the selected runtime.
- Keep one known-good previous version available during runtime upgrades.

## Questions to Answer Before Override Changes

- Do you need a custom `entrypoint`, or will the default startup path work?
- Does the service truly need Flexible, or only a configuration cleanup?
- Are JVM options documented so the next deploy is repeatable?
- Does the team know how runtime changes affect rollback and incident response?

## See Also

- [Java Guide Index](./index.md)
- [Configuration](./03-configuration.md)
- [Docker Flexible Recipe](./recipes/docker-flexible.md)
- [Platform: Standard vs Flexible](../../platform/standard-vs-flexible.md)
- [Best Practices: Scaling](../../best-practices/scaling.md)

## Sources

- [Java 11/17/21 Standard runtime](https://cloud.google.com/appengine/docs/standard/java-gen2/runtime)
- [Java Flexible runtime](https://cloud.google.com/appengine/docs/flexible/java/runtime)
- [Build custom runtimes for the Flexible environment](https://cloud.google.com/appengine/docs/flexible/custom-runtimes/build)
