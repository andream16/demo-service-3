# Todo API v1 Client

Spring Boot CLI app that demonstrates calling every endpoint of the [Todo API v1](specs/todo-api-v1.yaml).

The client code under `com.example.todoclient.v1` is generated from the OpenAPI spec at build time using `openapi-generator-maven-plugin`.

## Prerequisites

- Java 17+
- Maven 3.8+

## Build

```sh
mvn clean compile
```

## Run

Point `todo.api.base-url` at a running v1 server:

```sh
mvn spring-boot:run -Dspring-boot.run.arguments="--todo.api.base-url=http://localhost:8080"
```

The app creates a todo, fetches it, lists all, updates it, deletes it, and lists again.
