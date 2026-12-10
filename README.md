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

This project is a multi-module Maven build. The `app` module is the Spring Boot application itself (`harry-kart-app`), built in Java 21, and it exposes `POST /java/api/play`, matching the entry point named in the assignment above. The `blackbox-tests` module (`harry-kart-blackbox-tests`) contains end-to-end tests that start the real application as a separate process and send it requests over HTTP.

The build requires Java 21 and Maven.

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

To run the API from IntelliJ, open the project as a Maven project and run `HarryKartApp.main()`.

To run the API with Docker, see [Docker](#docker) below.

After the API starts, it listens on port 8080. Send a request like this:

```bash
curl -X POST http://localhost:8080/java/api/play \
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

1. It starts the application in a separate process using the Maven runtime classpath.
2. It waits until the application is ready.
3. It sends real HTTP requests, with both valid and invalid input.
4. It checks the status codes and the response bodies.
5. It stops the application.


Run the whole test suite with a single Maven command from the project root:

```bash
mvn verify
```

You do not need any manual steps.

> Note: If you have not already run `mvn install` for `app`, you cannot run `blackbox-tests` on its own from its own directory (`cd blackbox-tests && mvn verify`). The `blackbox-tests` module depends on `harry-kart-app` as a normal Maven dependency. Maven can resolve a sibling module like this only from within the reactor, for example by running `mvn verify` from the project root. It can also resolve it from the local `~/.m2` repository.

## Docker

```bash
docker build -t harry-kart-app .
docker run -p 8080:8080 harry-kart-app
```

## Assumptions

This section lists the interpretive choices made where the specification above did not state a rule. It also lists validation rules added beyond what the XSD states structurally.

1. If a horse's speed drops to zero or below at the start of a loop, the horse cannot move anymore. The implementation treats the horse as not finishing the race, and excludes it from the ranking. 
2. If fewer than 3 horses finish, `ranking` has fewer than 3 entries. If no horse finishes, `ranking` is an empty array.
3. If horses tie (have the same total time), the ranking uses their original order in `startList`.
4. `baseSpeed`'s unit isn't stated, so it's assumed to be meters per second, matching the loop length's meters. Doesn't affect correctness either way, since only relative ranking matters.
5. A race has 1 to 100 loops and 4 to 100 participants. Each loop before the final loop has exactly one adjustment per declared lane.
6. Lane numbers and base speeds are integers from 1 through 2,147,483,647. Lane numbers are unique within the start list. Speed adjustments range from −2,147,483,647 through 2,147,483,647.
7. Participant names must be non-blank and unique because the ranking identifies horses by name.
8. The request body may contain at most 2 MiB of XML. Larger bodies receive HTTP 413.
