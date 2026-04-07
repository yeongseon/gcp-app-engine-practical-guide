# How App Engine Works

App Engine provides an application-centric control plane for deploying and operating web services on Google Cloud.

You deploy code as a **version** inside a **service** that belongs to an App Engine **application**. Requests are routed through Google-managed front ends, traffic policies determine which versions receive requests, and instances are started, reused, or replaced according to environment and scaling settings.

## Three-Layer Operating Model

```mermaid
flowchart TB
    A[Management layer<br/>App Engine application, services, versions, traffic, IAM] --> B[Platform layer<br/>Standard or Flexible runtime, scaling, health, networking integration]
    B --> C[Application layer<br/>Code, dependencies, startup behavior, request handling]
```

| Layer | Main responsibility | Typical artifacts |
|---|---|---|
| Management | Deployment orchestration, traffic routing, version registry, policy surfaces | Application resource, services, versions, traffic splits, firewall rules |
| Platform | Runtime execution, instance lifecycle, scaling, connectivity | Standard sandbox or Flexible VM/container runtime, instances, VPC connector attachment |
| Application | Business logic and runtime behavior | Source code, dependencies, `app.yaml`, handlers, background logic |

## Core Resource Model

App Engine is easiest to understand through four core concepts.

- **Application**: The project-level App Engine resource created in a region.
- **Service**: A logical component of the application, often aligned to a deployable workload or API boundary.
- **Version**: A specific deployed release of a service.
- **Instance**: A running execution unit serving a version.

```mermaid
flowchart LR
    A[App Engine application] --> B[Service: default]
    A --> C[Service: api]
    B --> D[Version: v1]
    B --> E[Version: v2]
    C --> F[Version: v3]
    D --> G[Instances]
    E --> H[Instances]
    F --> I[Instances]
```

## Application Scope and Region Choice

An App Engine application is associated with a Google Cloud project and a region. That region choice is important because some capabilities, integration patterns, and latency characteristics depend on regional placement.

Operationally, this means:

- The App Engine application resource is not something you recreate casually.
- Regional placement should align with backend services and data residency requirements.
- Project structure and environment isolation decisions should be made early.

## Services as Architecture Boundaries

Services are how App Engine lets one application contain multiple independently deployable workloads.

Common uses:

- `default` for primary web traffic
- `api` for internal or public APIs
- `worker` for request-driven administrative endpoints or dedicated workload separation
- `admin` for operator-only interfaces protected by additional access controls

Services help with:

- independent version rollout
- separate scaling configuration
- blast-radius reduction
- cleaner ownership boundaries

## Versions as Release Units

A version is the core deployment unit in App Engine.

When you run a deployment such as:

```bash
gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID
```

you are creating a new version for a service. Promotion determines whether that version immediately receives traffic.

Important properties of versions:

- multiple versions of one service can exist at the same time
- traffic can be split between versions
- rollback is usually traffic redirection to a known-good version
- old versions can continue consuming resources if not cleaned up intentionally

## Instances and Runtime Execution

Instances are the running containers or runtime units that actually handle requests.

Their lifecycle depends on:

- Standard versus Flexible environment
- scaling mode
- current traffic volume
- warmup and startup behavior
- health outcomes and replacement events

Instance-level assumptions should stay conservative:

- do not assume one instance only
- do not assume local disk durability
- do not assume all requests from one user hit the same instance

## Control Plane to Request Path

```mermaid
sequenceDiagram
    participant Dev as Developer or CI
    participant A as App Engine control plane
    participant T as Traffic policy
    participant I as Version instances
    participant U as User
    Dev->>A: Deploy new version
    A->>T: Register version and traffic configuration
    U->>T: Send request
    T->>I: Route to selected service and version
    I-->>U: Return response
```

The key point is that deployment state and serving state are related but not identical. A version can exist without receiving production traffic, which is what makes controlled promotion and rollback possible.

## Request Routing Concepts

App Engine request routing depends on a combination of:

- hostname and custom domain mapping
- service selection
- dispatch rules when configured
- traffic splitting rules across versions

This makes App Engine more than a single-runtime hosting target. It is a small application platform with native routing and release management primitives.

## Standard and Flexible as Execution Substrates

The control plane vocabulary is the same across environments, but runtime behavior differs.

| Topic | Standard | Flexible |
|---|---|---|
| Runtime model | Google-managed language runtime or supported runtime container behavior | Docker container on Compute Engine VM |
| Startup and scale characteristics | Often faster scale-out, stronger platform constraints | More flexibility, more VM-like behavior |
| Customization | Lower OS-level customization | Higher customization |

That is why environment choice affects not just deployment syntax but architecture, latency, and cost behavior.

## What App Engine Manages for You

App Engine removes much of the routine work of running a web platform.

Managed areas include:

- deployment registration and version inventory
- request routing and front-end handling
- instance creation and retirement
- platform-aware scaling behavior
- logging and monitoring integration surfaces
- traffic splitting and version serving control

## What Your Team Still Owns

App Engine is managed, but it is not responsibility-free.

You still own:

- application correctness
- dependency security and runtime efficiency
- IAM design and service account permissions
- VPC and backend connectivity design
- version lifecycle hygiene
- rollout safety and rollback planning

## Design Rules That Prevent Confusion

1. Treat the application as the regional project-level container.
2. Treat services as architecture boundaries.
3. Treat versions as immutable release candidates.
4. Treat instances as disposable runtime capacity.
5. Treat traffic policies as part of deployment, not a separate afterthought.

!!! note
    The most common App Engine misunderstanding is assuming the platform is only a runtime host.
    In practice, it is a deployment, routing, scaling, and identity-aware control plane around your application code.

## Validation Checklist

- You can explain how application, service, version, and instance differ.
- You know that deployment and promotion are distinct actions.
- You understand that version coexistence enables canary rollout and rollback.
- You understand why local instance state should not be treated as durable system state.

## See Also

- [Platform Index](./index.md)
- [Standard vs Flexible](./standard-vs-flexible.md)
- [Request Lifecycle](./request-lifecycle.md)
- [Services and Versions](./services-and-versions.md)
- [Resource Relationships](./resource-relationships.md)

## Sources

- [App Engine overview](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [App Engine environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [Creating and managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
