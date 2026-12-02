# Rest Assured API Test Framework

A maintainable API automation framework built with Java, Maven, Rest Assured, and TestNG. It validates the [Restful Booker](https://restful-booker.herokuapp.com/) API through reusable clients, shared specifications, configuration-driven environments, JSON Schema checks, Allure reporting, and GitHub Actions.

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [Running Tests](#running-tests)
- [Test Coverage](#test-coverage)
- [Reports](#reports)
- [Logging](#logging)
- [Continuous Integration](#continuous-integration)
- [Adding a Test](#adding-a-test)
- [Project Structure](#project-structure)
- [Why This Framework Is Useful](#why-this-framework-is-useful)
- [Troubleshooting](#troubleshooting)

## Features

- Reusable API client for booking endpoints
- Centralized request and response specifications
- Environment and timeout configuration through properties, system properties, or environment variables
- TestNG suite and group-based execution
- HTTP status, content type, JSON field, and JSON Schema validation
- Positive and negative test scenarios
- Log4j2 and Rest Assured diagnostic logging
- Allure test results with Epic, Feature, Story, and severity metadata
- Maven Surefire reports
- GitHub Actions workflow for push, pull request, and manual builds

## Architecture

The framework separates test scenarios, API operations, shared specifications, and configuration so that endpoint and test changes remain isolated.

```text
TestNG Suite
    |
    v
Test Classes
    |
    v
Booking API Client
    |
    v
Request / Response Specifications
    |
    v
Framework Configuration
    |
    v
Restful Booker API
```

### Execution Flow

1. Maven starts Surefire using `testng/BookingTesting.xml`.
2. TestNG executes the selected groups and test methods.
3. A test invokes a method from `BookingApi`.
4. The API client applies the shared JSON request specification.
5. `FrameworkConfig` resolves the base URI and connection settings.
6. Rest Assured sends the HTTP request.
7. The test validates status codes, content types, JSON values, and response schemas.
8. Maven, Surefire, and Allure generate reports from the execution.

## Technology Stack

| Technology | Version | Purpose |
| --- | --- | --- |
| Java | 21 | Application language and runtime |
| Apache Maven | 3.9+ recommended | Dependency management and build execution |
| Rest Assured | 6.3.0 | REST API request and response testing |
| TestNG | 7.11.0 | Test organization and execution |
| Hamcrest | 2.2 | Matcher-based assertions |
| JSON Schema Validator | 6.3.0 | API response contract validation |
| Log4j2 | 2.25.2 | Diagnostic logging |
| Allure TestNG | 2.29.1 | Test reporting |
| GitHub Actions | - | Continuous integration |

## Prerequisites

Install the following before running the suite:

- [Java JDK 21](https://adoptium.net/)
- [Apache Maven 3.9+](https://maven.apache.org/download.cgi)
- Network access to the configured API
- Allure CLI (optional, for generating or serving Allure reports)

Verify the installation:

```shell
java -version
mvn -version
```

## Getting Started

Clone the repository and enter the project directory:

```shell
git clone <repository-url>
cd restassured-framework
```

Restore dependencies and run the default suite:

```shell
mvn clean test
```

The default TestNG suite is:

```text
testng/BookingTesting.xml
```

> The public Restful Booker demo service may be unavailable or change over time. Use `API_BASE_URI` or `api.baseUri` to point the suite to a stable test environment.

## Configuration

Settings are resolved in the following order:

1. JVM or Maven system properties
2. Environment variables
3. `src/test/resources/config/framework.properties`

| Setting | System property | Environment variable | Default |
| --- | --- | --- | --- |
| API base URI | `api.baseUri` | `API_BASE_URI` | `https://restful-booker.herokuapp.com` |
| Connect timeout | `api.connectTimeoutMs` | `API_CONNECT_TIMEOUT_MS` | `5000` ms |
| Read timeout | `api.readTimeoutMs` | `API_READ_TIMEOUT_MS` | `10000` ms |

The base URI must be an absolute HTTP or HTTPS URI. Timeout values must be positive integers.

### Override with Maven

```shell
mvn clean test -Dapi.baseUri=https://your-test-api.example
```

### Override with Environment Variables

PowerShell:

```powershell
$env:API_BASE_URI="https://your-test-api.example"
$env:API_CONNECT_TIMEOUT_MS="5000"
$env:API_READ_TIMEOUT_MS="10000"
mvn clean test
```

macOS/Linux:

```shell
export API_BASE_URI="https://your-test-api.example"
export API_CONNECT_TIMEOUT_MS="5000"
export API_READ_TIMEOUT_MS="10000"
mvn clean test
```

## Running Tests

Run the configured TestNG suite:

```shell
mvn clean test
```

Run the full Maven verify lifecycle:

```shell
mvn clean verify
```

Run tests with Maven system properties:

```shell
mvn clean test -Dapi.baseUri=https://your-test-api.example
```

The suite currently includes the `smoke` and `booking` TestNG groups.

## Test Coverage

| Test | Coverage |
| --- | --- |
| List bookings | Validates HTTP 200, JSON content type, and a non-empty list of positive booking IDs |
| Retrieve booking details | Retrieves a listed booking and validates status, content type, and response JSON Schema |
| Reject invalid booking ID | Verifies that zero or negative IDs are rejected before an HTTP request |
| Unknown booking | Verifies that an unknown booking identifier returns HTTP 404 |

## Reports

### Maven Surefire

Surefire reports are written to:

```text
target/surefire-reports/
```

Open `target/surefire-reports/index.html` to view the HTML report.

### Allure

Allure result files are written to:

```text
target/allure-results/
```

Serve the report locally:

```shell
allure serve target/allure-results
```

Generate a static report:

```shell
allure generate target/allure-results --clean -o target/allure-report
```

## Logging

The framework uses Log4j2 for console diagnostics. Its configuration is located at:

```text
src/test/resources/log4j2-test.xml
```

- API client methods log the HTTP method and endpoint.
- Rest Assured logs request or response details when validation fails.
- Avoid logging credentials, tokens, personal data, or other sensitive values.

## Continuous Integration

The workflow in `.github/workflows/api-tests.yml` runs when:

- Code is pushed
- A pull request is created or updated
- The workflow is triggered manually

The workflow performs the following:

1. Checks out the source code.
2. Installs Temurin JDK 21.
3. Restores and caches Maven dependencies.
4. Runs `mvn --batch-mode --no-transfer-progress clean verify`.
5. Uploads Allure results as a workflow artifact.

Configure a repository or environment variable named `API_BASE_URI` to run CI tests against a stable test environment.

## Adding a Test

1. Add an endpoint operation to `com.qa.framework.client`.
2. Reuse `RequestSpecifications` and `ResponseSpecifications`.
3. Add a TestNG method to `com.qa.framework.tests`.
4. Add an appropriate TestNG group.
5. Add Allure Epic, Feature, Story, and severity metadata.
6. Validate status codes, content types, JSON fields, and schemas as needed.
7. Add invalid-input checks before HTTP execution where applicable.
8. Run `mvn clean verify` before committing.

## Project Structure

```text
restassured-framework/
|-- .github/
|   `-- workflows/
|       `-- api-tests.yml
|-- src/
|   `-- test/
|       |-- java/
|       |   `-- com/qa/framework/
|       |       |-- client/
|       |       |-- config/
|       |       |-- spec/
|       |       `-- tests/
|       `-- resources/
|           |-- config/
|           |-- schemas/
|           `-- log4j2-test.xml
|-- testng/
|   `-- BookingTesting.xml
|-- pom.xml
`-- README.md
```

| Package or file | Responsibility |
| --- | --- |
| `com.qa.framework.tests` | Test scenarios, assertions, groups, and Allure metadata |
| `com.qa.framework.client` | Endpoint-specific HTTP operations |
| `com.qa.framework.spec` | Shared request and response specifications |
| `com.qa.framework.config` | Configuration loading and validation |
| `framework.properties` | Default environment settings |
| `booking-response.schema.json` | Booking response JSON contract |
| `log4j2-test.xml` | Test logging configuration |
| `BookingTesting.xml` | TestNG suite and group selection |
| `api-tests.yml` | GitHub Actions CI workflow |

## Why This Framework Is Useful

- **Maintainable:** Separation between test, endpoint, specification, and configuration layers reduces duplication.
- **Reusable:** Shared specifications and API clients can support additional endpoints.
- **Environment-independent:** The suite can target public or private environments through configuration.
- **Fast to troubleshoot:** Validation logging, Log4j2, Surefire, and Allure expose failures clearly.
- **CI-ready:** GitHub Actions provides repeatable automated execution.
- **Contract-aware:** JSON Schema validation checks response structure, not only selected values.
- **Scalable:** New tests and endpoints can follow established package and class patterns.

## Troubleshooting

### No tests execute

Confirm that `testng/BookingTesting.xml` exists and includes the expected `smoke` or `booking` groups.

### API is unavailable

Set `API_BASE_URI` to a reachable environment and verify network access.

### Timeout errors

Increase `api.connectTimeoutMs` or `api.readTimeoutMs`, and verify that the target service is healthy and reachable.

### Allure report is unavailable

Confirm that `target/allure-results` was created, install Allure CLI, and run:

```shell
allure serve target/allure-results
```
