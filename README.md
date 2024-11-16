# Demo for a Backend with Web (or REST) API in Java using Quarkus

## Development mode

You can run your application in dev mode that enables live coding using:

```shell script
mvn compile quarkus:dev
```

## Unit Testing

* When Quarkus is running in dev mode, all unit tests are executed when pressing `r` in the console. 
* All unit tests are executed when the app is build with `mvn package`.
* Integration tests are disabled in `pom.xml`, therefore, `mvn verify` does not work with this POM-file.

## Integration Testing

* Integration tests are marked at the end of the file name with `IT`, for example `UniversityWebControllerIT.java`.
* There is a separate POM-file named `pom-docker.xml` for integration testing.
* It starts the app in a Docker container and executes the integration tests against it.
* You ***must*** start the integration test like this:

```shell script
mvn -f pom-docker.xml clean verify -Dquarkus.http.test-port=8080 -Dquarkus.http.test-host=localhost
```


## Packaging and running the application

The application can be packaged using:

```shell script
mvn package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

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




