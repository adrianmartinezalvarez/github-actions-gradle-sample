# From a greeting to a green Gradle build

A small HTTP endpoint demonstrates how a change travels through compilation, controller tests, PMD and GitHub Actions. The original English response remains the default. Spanish adds a visible check that request binding and UTF-8 encoding work together.

## Run and exercise the app

Install JDK 21. From the repository root, let the wrapper download the pinned Gradle distribution on first use.

```sh
bash gradlew --no-daemon build
bash gradlew bootRun
```

On Windows use `gradlew.bat`. The app listens on loopback port 8080. Try these links from a browser or inspect the headers with `curl -i`.

| Request | Response |
| --- | --- |
| [Default greeting](http://127.0.0.1:8080/) | 200 · Hello World! |
| [Spanish](http://127.0.0.1:8080/?lang=es) | 200 · ¡Hola mundo! |
| [Unknown code](http://127.0.0.1:8080/?lang=other) | 400 · Use lang=en or lang=es |
| `POST /` | 405 · Method not allowed |

Stop the service with Ctrl+C. If another app uses 8080, run `bash gradlew bootRun --args='--server.port=8081'` and change the port in the links.

## Follow a change

1. Open the [controller](src/main/java/com/example/githubactions/controller/HelloController.java). The map holds fixed responses, so query text is never reflected. Language lookup uses a fixed locale.
2. Add a new language to a feature branch and extend the [HTTP tests](src/test/java/com/example/githubactions/GithubActionsApplicationTests.java). Keep the fallback guidance synchronized.
3. Run `bash gradlew check`. Inspect `build/reports/tests/test/index.html` and `build/reports/pmd/`. Then run `bash gradlew bootJar` for an executable archive.
4. Open a pull request. The [build workflow](.github/workflows/build-gradle-project.yml) validates the wrapper JAR, lints workflows and runs a full build with read-only repository permissions. The same checks run on pushes to `main`.

## Build and maintenance

[The build](build.gradle) uses the Spring Boot 4.2.1 BOM, Java 21, compiler warnings as errors, JUnit and PMD error-prone and security rules on both Java source sets. The [wrapper properties](gradle/wrapper/gradle-wrapper.properties) include the official Gradle 9.9.4 binary checksum. Confirm any version change against the [Gradle distribution checksums](https://gradle.org/release-checksums/).

Dependabot checks Gradle and Actions monthly. The [scheduled review](.github/workflows/monthly-security.yml) scans Git history, source and dependencies independently. This sample has no database, credentials, deployment job or public listener.

## Check the packaged libraries

After a clean build, run `bash scripts/check-runtime.sh build/libs` with Trivy 0.77.0 and jq installed. The [script](scripts/check-runtime.sh) copies one executable JAR to a temporary directory and checks its nested Spring Boot libraries. It fails on an incomplete scan, missing package evidence or any fixable high or critical finding. If several versions are present, clean the output and build again.

CI verifies the scanner download against its SHA-256 digest and runs the same check after the tests. Only counts are printed. A successful run covers recognized packages in the executable at scan time. Test tools and build plugins are outside this artifact check.
