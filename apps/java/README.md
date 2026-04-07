# Java Reference App

Minimal Spring Boot application for Google App Engine Standard.

## Files

- `app.yaml` — App Engine runtime and scaling configuration
- `pom.xml` — Maven build definition
- `src/main/java/com/example/appengine/Application.java` — Spring Boot app and endpoints

## Local Run

```bash
./mvnw spring-boot:run
```

If Maven Wrapper is unavailable in your environment, use installed Maven:

```bash
mvn spring-boot:run
```

## Deploy

```bash
gcloud app deploy app.yaml \
    --project=$PROJECT_ID \
    --version=$VERSION_ID
```

## Endpoints

- `/` — service metadata response
- `/healthz` — health check response
