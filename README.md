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
- Java 21, with `java` available on `PATH`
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

Run the unit tests and create JaCoCo execution data. In IntelliJ, use the Maven window to run `clean` and then `verify`. Or use the Maven Wrapper from the project root:

**Windows PowerShell**

```powershell
.\mvnw.cmd --batch-mode clean verify
```

**macOS or Linux**

```bash
./mvnw --batch-mode clean verify
```

### Generate the JaCoCo helper report

The helper classes measured by this report are in `src/test/java` and compile to `target/test-classes`. The default Maven JaCoCo report does not include these test classes, so use JaCoCo’s command-line report with the class files listed below. Run this after `clean verify`, which creates `target/jacoco.exec`.

**Windows PowerShell**

```powershell
Invoke-WebRequest -Uri "https://repo.maven.apache.org/maven2/org/jacoco/org.jacoco.cli/0.8.16/org.jacoco.cli-0.8.16-nodeps.jar" -OutFile "target/jacococli-0.8.16-nodeps.jar" -UseBasicParsing

java -jar "target/jacococli-0.8.16-nodeps.jar" report "target/jacoco.exec" `
  --classfiles "target/test-classes/apitests/config/ApiConfig.class" `
  --classfiles "target/test-classes/apitests/data/TestDataLoader.class" `
  --classfiles "target/test-classes/apitests/hooks/AuthenticationHooks.class" `
  --sourcefiles "src/test/java" `
  --html "target/site/jacoco-helpers" `
  --name "Sparta API test framework helpers"
```

**macOS or Linux**

```bash
curl -fsSL "https://repo.maven.apache.org/maven2/org/jacoco/org.jacoco.cli/0.8.16/org.jacoco.cli-0.8.16-nodeps.jar" \
  -o target/jacococli-0.8.16-nodeps.jar

java -jar target/jacococli-0.8.16-nodeps.jar report target/jacoco.exec \
  --classfiles target/test-classes/apitests/config/ApiConfig.class \
  --classfiles target/test-classes/apitests/data/TestDataLoader.class \
  --classfiles target/test-classes/apitests/hooks/AuthenticationHooks.class \
  --sourcefiles src/test/java \
  --html target/site/jacoco-helpers \
  --name "Sparta API test framework helpers"
```

Run the Cucumber API scenarios against the running Docker API:

**Windows PowerShell**

```powershell
.\mvnw.cmd --batch-mode -Dtest=CucumberTestRunner test
```

**macOS or Linux**

```bash
./mvnw --batch-mode -Dtest=CucumberTestRunner test
```

The Cucumber scenarios may report failures that match known API defects. Review the defect log to distinguish those from framework failures.

## Find the reports

- Cucumber HTML: `target/cucumber.html`
- Cucumber JSON: `target/cucumber.json`
- Unit test results: `target/surefire-reports/`
- JaCoCo helper coverage: `target/site/jacoco-helpers/index.html`

GitHub Actions runs the unit tests for pull requests to `master`. The required status check is named **Unit tests and coverage**. Cucumber API tests are run locally because they need the Docker API and credentials.

## Contributing

Work on a branch and open a pull request to `master`. The required **Unit tests and coverage** check must pass before merging. Keep credentials, tokens, local environment files and generated `target/` files out of commits.
