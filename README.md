# Harry-Kart
## Description
Harry-Kart in a special kind of horse racing.

The horses participating have a base speed, they can run with that speed indefinitely.
The track is a 1000 meters loop and is divided in lanes, each horse runs on a lane and every lane has the same length.   
The horses run the first loop at their base speed but at the end of each loop they find a power-up or power-down.

The power-ups/downs are numbers, negative or positive, representing how much the horse speeds up or slows down.

Your task is to compute the top 3 ranking.

## Example 1

### Input

**Number of loops:** 3

**Start List:**

| Lane | Horse name     | Base speed |
|------|----------------|------------|
| 1    | TIMETOBELUCKY  | 10         |
| 2    | CARGO DOOR     | 10         |
| 3    | HERCULES BOKO  | 10         |
| 4    | WAIKIKI SILVIO | 10         |

**Power-Ups/Downs:**

| Loop | Lane 1 | Lane 2 | Lane 3 | Lane 4 |
|------|--------|--------|--------|--------|
| 1    | 1      | 1      | 0      | -2     |
| 2    | 1      | -1     | 2      | -2     |

### Result

| Position | Horse Name    |
|----------|---------------|
| 1st      | TIMETOBELUCKY |
| 2nd      | HERCULES BOKO |
| 3rd      | CARGO DOOR    |


## Example 2

### Input

**Number of loops:** 3

**Start List:**

| Lane | Horse name     | Base speed |
|------|----------------|------------|
| 1    | TIMETOBELUCKY  | 10         |
| 2    | CARGO DOOR     | 10         |
| 3    | HERCULES BOKO  | 10         |
| 4    | WAIKIKI SILVIO | 10         |

**Power-Ups/Downs:**

| Loop | Lane 1 | Lane 2 | Lane 3 | Lane 4 |
|------|--------|--------|--------|--------|
| 1    | 0      | 0      | 1      | 3      |
| 2    | 10     | 0      | 0      | 1      |

### Result

| Position | Horse Name    |
|----------|---------------|
| 1st      | WAIKIKI SILVIO|
| 2nd      | TIMETOBELUCKY |
| 3rd      | HERCULES BOKO |


## Example 3

### Input

**Number of loops:** 3

**Start List:**

| Lane | Horse name     | Base speed |
|------|----------------|------------|
| 1    | TIMETOBELUCKY  | 10         |
| 2    | CARGO DOOR     | 10         |
| 3    | HERCULES BOKO  | 10         |
| 4    | WAIKIKI SILVIO | 10         |

**Power-Ups/Downs:**

| Loop | Lane 1 | Lane 2 | Lane 3 | Lane 4 |
|------|--------|--------|--------|--------|
| 1    | 6      | 10     | 4      | 0      |
| 2    | 0      | -10    | 5      | 15     |

### Result

| Position | Horse Name    |
|----------|---------------|
| 1st      | HERCULES BOKO |
| 2nd      | TIMETOBELUCKY |
| 3rd      | WAIKIKI SILVIO|

## Implementation
The assignment has to be implemented as a spring boot application. Here you will find a boilerplate application implemented in both Java and Kotlin, choose whichever of the two you prefer. Feel free to delete the files you don't need.
We have set the java version to 15, but you are not required to use Java 15. You can in fact set a lower Java version if you prefer, however Java 8 is minimum. Please note that the boilerplate uses the text blocks feature from Java 15 (so you might have to remove that piece of code first).

The input is provided as an XML document (see examples ```/src/main/resources/input_0.xml```, ```/src/main/resources/input_1.xml``` and ```/src/main/resources/input_2.xml```),
in case you need it we provide the XML schema for it (```/src/main/resources/input.xsd```)

The output must be a json document of this form:
```json
{
   "ranking": [
      {"position": 1, "horse": "TIMETOBELUCKY"},
      {"position": 2, "horse": "HERCULES BOKO"},
      {"position": 3, "horse": "CARGO DOOR"}
   ]
}
```

The application we provide has two rest endpoints accepting XML and returning JSON (http://localhost:8080/java/api/play and http://localhost:8080/kotlin/api/play), you can use any of them as entry point.

When you are done, zip the project (without the target folder) and send it back to us. You can leave the .git folder if you want.

---

# Implementation notes

The rest of this document describes this implementation. It covers how to build the application, how to run it, and how to run its tests. It also covers the assumptions made where the specification above did not state a rule.

## Project structure

This project is a multi-module Maven build. The `app` module is the Spring Boot application itself (`harry-kart-app`), built in Java 21, and it exposes `POST /api/play`. The `blackbox-tests` module (`harry-kart-blackbox-tests`) contains end-to-end tests that start the real application as a separate process and send it requests over HTTP.

The build requires Java 21 and Maven. The implementation does not use Kotlin anywhere. JAXB code generation from the input and output XSDs only produces Java, so the implementation uses a single language throughout.

## Build

Run this command from the project root to build both modules in the correct order:

```bash
mvn clean install -DskipTests
```

Run this command to also run the unit tests for the `app` module:

```bash
mvn clean verify -pl app
```

## Run the API

Using Maven, run this command:

```bash
mvn spring-boot:run -pl app
```

To build and run the packaged jar, run these commands:

```bash
mvn -pl app package -DskipTests
java -jar app/target/harry-kart-app-1.0-SNAPSHOT-exec.jar
```

To run the API from IntelliJ, use the included `Run Harry-Kart API` run configuration. See [IntelliJ run configurations](#intellij-run-configurations) below.

To run the API with Docker, see [Docker](#docker) below.

After the API starts, it listens on port 8080. Send a request like this:

```bash
curl -X POST http://localhost:8080/api/play \
  -H "Content-Type: application/xml" \
  --data-binary @app/src/main/resources/input_0.xml
```

A health check endpoint is also available, through `spring-boot-starter-actuator`:

```bash
curl http://localhost:8080/actuator/health
# {"status":"UP"}
```

## Blackbox tests

The `blackbox-tests` module tests the application in these steps:

1. It starts the real packaged application as a separate operating system process.
2. It waits until the application is ready.
3. It sends real HTTP requests, with both valid and invalid input.
4. It checks the status codes and the response bodies.
5. It stops the application.

The module does not use a Spring test context. It sends requests to the application over HTTP only, the same way a real client does.

Run the whole test suite with a single Maven command from the project root:

```bash
mvn verify
```

This command does four things, in order:

1. It starts the application, using the `start` goal of `spring-boot-maven-plugin`.
2. It waits for the application to be ready.
3. It runs the blackbox tests, using `maven-failsafe-plugin`.
4. It stops the application, using the `stop` goal.

You do not need any manual steps.

> Note: If you have not already run `mvn install` for `app`, you cannot run `blackbox-tests` on its own from its own directory (`cd blackbox-tests && mvn verify`). The `blackbox-tests` module depends on `harry-kart-app` as a normal Maven dependency. Maven can resolve a sibling module like this only from within the reactor, for example by running `mvn verify` from the project root. It can also resolve it from the local `~/.m2` repository.

## Docker

```bash
docker build -t harry-kart-app .
docker run -p 8080:8080 harry-kart-app
```

The image uses a multi-stage build. The build stage uses Maven and the JDK. The runtime stage uses the minimal `eclipse-temurin:21-jre-alpine` image. The image contains only the `app` module's jar. The `blackbox-tests` module is used only during development. The build does not copy it into the image, and does not build it as part of the image.

The image also declares a `HEALTHCHECK` that polls `/actuator/health`. Because of this, once the container starts, `docker ps` reports it as `healthy` or `unhealthy`.

## IntelliJ run configurations

The project includes two shared run configurations in `.idea/runConfigurations`. IntelliJ shows them automatically in its run configuration dropdown.

The `Run Harry-Kart API` configuration launches `HarryKartApp` directly, on port 8080.

The `Blackbox Tests` configuration is a JUnit configuration for `HarryKartBlackboxIT`. The blackbox tests send requests to the application over plain HTTP, and do not use a Spring context of their own. Because of this, you can run them individually. Start the API first. Then open `HarryKartBlackboxIT`. Use the IntelliJ gutter run icons to run one test method at a time, or run the whole class with this configuration.

Workflow:

1. Run the `Run Harry-Kart API` configuration.
2. Wait for `Started HarryKartApp` in the console.
3. Run the `Blackbox Tests` configuration, or individual test methods, against the running API.

## Assumptions

This section lists the interpretive choices made where the specification above did not state a rule. It also lists validation rules added beyond what the XSD states structurally.

### Race logic

1. The total time for a horse is the sum, over every loop, of `1000 / speed during that loop`. A power-up or power-down applies at the end of a loop, and it changes the speed for the whole next loop. The speed changes as a step between loops, not gradually during a loop.
2. If a horse's speed drops to zero or below at the start of a loop, the horse cannot move anymore. The implementation treats the horse as not finishing the race, and excludes it from the ranking. This is not an error, and the horse does not get an infinite time.
3. If fewer than 3 horses finish, `ranking` has fewer than 3 entries. If no horse finishes, `ranking` is an empty array.
4. If horses tie (have the same total time), the ranking uses their original order in `startList`. The specification does not state a rule for ties, and none of the three examples above have a tie.
5. The specification does not state a unit for the base speed. The only unit in the specification is "1000 meters" for the loop length. This does not affect correctness. The task only asks for a relative ranking, and the same unit on every horse's speed cannot change the relative order. However, `baseSpeed` is documented in `input.xsd` as meters per second. The code names it `baseSpeedInMetersPerSecond`, to match the unit of the loop length.

### Validation rules

These rules are enforced in `HarryKartRequestValidator`, in addition to the structural XML-schema validation against `input.xsd`.

6. `numberOfLoops`, each participant's `lane`, and each participant's `baseSpeed` must be strictly positive. The value of a power-up or power-down can be negative. A negative value is how a slow-down works.
7. Each participant's `name` must not be blank.
8. No two participants can have the same lane, and no two participants can have the same name.
9. The request can have at most 100 participants and at most 100 loops. Each lane number and each loop number can be at most 100. These limits keep the worst-case request size bounded. The XSD itself has no upper bound.
10. `powerUps` must contain exactly `numberOfLoops − 1` loop entries. No two of these entries can have the same loop number.
11. Each loop's lane entries must match the full set of declared participant lanes exactly. A loop cannot be missing a lane, cannot contain a lane number that does not exist, and cannot repeat a lane number.
12. The application makes sure that the request matches the schema, before it runs any of the rules above. This schema check is real JAXB/XSD validation against `input.xsd`, and it includes hardening against XXE and DTD attacks. If the request has a structural problem, such as the wrong type or a missing required element or attribute, the application rejects it. It uses a generic schema-violation message. The rules above produce a separate, specific message for each field instead.

### Known, disclosed gaps

These are gaps that the implementation judged to be low-value or unusual to check. They are not silently ignored.

13. The implementation does not separately check for duplicate singular top-level elements, for example two `<numberOfLoops>` elements. It also does not separately check the order of elements. Schema validation already enforces both of these.
