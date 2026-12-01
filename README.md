# Sparta API Test Framework

This project tests the Sparta Academy API with Java, Cucumber and RestAssured. The API scenarios send real HTTP requests to the Dockerized API. Mockito is used only in unit tests where isolating a dependency is useful.

The scenarios check the API’s expected behaviour. A failure may reveal a known API defect; compare it with the project’s defect log before treating it as a framework problem.

## How it fits together

```mermaid
flowchart LR
    A[Gherkin features] --> B[Cucumber runner]
    B --> C[Hooks and step definitions]
    C --> D[ApiClient and RestAssured]
    D --> E[Sparta Academy API in Docker]
    F[ApiConfig and environment variables] --> D
    G[ScenarioContext and test data] --> C
```

## Requirements

- Git
- Java 21
- Docker Desktop and access to the course-provided Sparta Academy API container or Dockerfile
- Maven is not required; the Maven Wrapper downloads and uses Maven 3.10.2

## Get the project

```bash
git clone https://github.com/kObidike/sparta-api-test-framework.git
cd sparta-api-test-framework
```

## Start the API

Start Docker Desktop and wait for it to be ready. If the API container already exists, start it and check that it is running:

```bash
docker ps -a
docker start <container-name-or-id>
docker ps
```

If you need to build the API container, use the **separate API project’s Dockerfile directory**, not this framework directory:

```bash
docker build -t spartaacademyapi .
docker run -d -p 8080:8080 -p 8081:8081 spartaacademyapi
```

Check that Swagger loads at [http://localhost:8080/swagger/index.html](http://localhost:8080/swagger/index.html).

## Set API environment variables

`API_BASE_URL` is optional and defaults to `http://localhost:8080`. `API_USERNAME` and `API_PASSWORD` must be set using your course-provided test credentials. Set them in the terminal you’ll use to run the tests, or in IntelliJ’s run configuration. Do not put credentials or tokens in project files.

**Windows PowerShell**

```powershell
$env:API_BASE_URL = "http://localhost:8080"
$env:API_USERNAME = "<your-test-username>"
$env:API_PASSWORD = "<your-test-password>"
```

**macOS or Linux**

```bash
export API_BASE_URL="http://localhost:8080"
export API_USERNAME="<your-test-username>"
export API_PASSWORD="<your-test-password>"
```

## Run the tests

Run unit tests and generate the JaCoCo coverage report:

```powershell
.\mvnw.cmd --batch-mode clean verify
```

Run the Cucumber API scenarios against the running Docker API:

```powershell
.\mvnw.cmd --batch-mode -Dtest=CucumberTestRunner test
```

On macOS or Linux, use `./mvnw` in place of `.\mvnw.cmd`.

The Cucumber scenarios may report failures that match known API defects. Review the defect log to distinguish those from framework failures.

## Find the reports

- Cucumber HTML: `target/cucumber.html`
- Cucumber JSON: `target/cucumber.json`
- Unit test results: `target/surefire-reports/`
- JaCoCo coverage: `target/site/jacoco/index.html`

GitHub Actions runs the unit tests and coverage check for pull requests to `master`. Cucumber API tests are run locally because they need the Docker API and credentials.

## Contributing

Work on a branch and open a pull request to `master`. The required **Unit tests and coverage** check must pass before merging. Keep credentials, tokens, local environment files and generated `target/` files out of commits.