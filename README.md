# Demo for a Backend with Web (or REST) API in Java using Quarkus

This repository contains a demo of implementing the hexagonal architecture in Java using the Quarkus framework. It includes a Web API (that can be developed further into a REST API), a core domain component, and a persistence component using JPA and Hibernate. It uses the H2 database. 

***Important:*** This repository is only for demonstration. Don't consider this repository's design decisions to be a *good* or even the *best* solution. It contains different types of error handling to show you some options. The domain component is extremely simple. It does not use further design patterns, such as the Template pattern, that would make sense in some situations, but reading the code would be more complex. It does not include sophisticated libraries for object mapping. It does not contain test cases because this is one of the exercises students should work on. 

## Development Mode

You can run the application in development mode that enables live coding using:

```shell script
mvn compile quarkus:dev
```

## Unit Testing

* When Quarkus is running in dev mode, all unit tests are executed when pressing `r` in the console. 
* All unit tests are executed when the app is built with the `mvn package`.
* Integration tests are disabled in `pom.xml`; therefore, `mvn verify` does not work with this POM file.

## Integration Testing

* Integration tests are marked at the end of the file name with `IT`, for example `UniversityWebControllerIT.java`.
* There is a separate POM-file named `pom-docker.xml` for integration testing.
* It starts the app in a Docker container and executes the integration tests against it.
* You ***must*** start the integration test like this:

```shell script
mvn -f pom-docker.xml clean verify -Dquarkus.http.test-port=8080 -Dquarkus.http.test-host=localhost
```

When you call this `pom-docker.xml` file without the given properties, Quarkus will start the Docker container and in addition start a test server as well.

## Packaging and running the application

The application can be packaged using:

```shell script
mvn package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory. The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`. If you want to build an _über-jar_, execute the following command:

```shell script
mvn package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Docker

Create a Docker image:

```shell script
docker build -f src/test/docker/Dockerfile --tag myapp:1.0 .
```

Start the container:

```shell script
docker run --rm -p 8080:8080 myapp:1.0
```




