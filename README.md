GitHub Organization Access Report

## Overview

This project is a Spring Boot application that generates a GitHub organization access report. It retrieves all repositories from a GitHub organization, fetches the collaborators for each repository, and returns a consolidated report showing which users have access to which repositories along with their permission levels.

---

## Prerequisites

- Java 21
- Maven 3.9+
- GitHub Personal Access Token (PAT)
- Access to a GitHub Organization

---

## Configuration

Create an `application.properties` file in `src/main/resources` and configure the following properties:

```properties
server.port=8081

github.base-url=https://api.github.com
github.organization=YOUR_ORGANIZATION_NAME
github.token=YOUR_GITHUB_PAT

github.per-page=100
github.max-concurrent-requests=10
```

Replace:

- `YOUR_ORGANIZATION_NAME` with your GitHub organization.
- `YOUR_GITHUB_PAT` with your Personal Access Token.

---

# How to Run the Project

Clone the repository.

```bash
git clone https://github.com/your-username/github-access-report.git
```

Navigate to the project.

```bash
cd github-access-report
```

Build the project.

```bash
mvn clean install
```

Run the application.

```bash
mvn spring-boot:run
```

Or start the application directly from your IDE by running:

```
GithubAccessReportApplication
```

The application will start on:

```
http://localhost:8081
```

---

# Authentication

The application authenticates with the GitHub REST API using a GitHub Personal Access Token (PAT).

The token is configured using:

```properties
github.token=YOUR_GITHUB_PAT
```

Every request sent through `WebClient` includes the following HTTP headers:

```
Authorization: Bearer <GitHub PAT>
Accept: application/vnd.github+json
X-GitHub-Api-Version: 2022-11-28
```

These headers allow the application to securely access GitHub organization repositories and collaborator information.

---

# Calling the API

Once the application is running, send a GET request to:

```
GET http://localhost:8081/api/access-report
```

### Example Response

```json
{
  "ChandanSharma79": [
    {
      "repository": "backend",
      "permission": "admin"
    },
    {
      "repository": "frontend",
      "permission": "admin"
    },
    {
      "repository": "devops",
      "permission": "admin"
    }
  ]
}
```

---

# Design Decisions

The following design decisions were made during implementation:

- **Spring WebFlux and WebClient** were used instead of `RestTemplate` because `WebClient` is the recommended client for modern Spring applications and supports non-blocking I/O.

- **Reactive programming** (`Mono` and `Flux`) was used to efficiently handle multiple GitHub API requests.

- **Pagination** was implemented to support organizations with a large number of repositories.

- **Concurrent repository processing** was added to improve performance when fetching collaborators for multiple repositories. The maximum number of concurrent requests is configurable using:

```properties
github.max-concurrent-requests
```

- **Configuration properties** are externalized using `@ConfigurationProperties`, making the application easier to configure without changing the source code.

- **Java Records** were used for DTOs to keep the code concise and immutable.

- **Permission mapping** converts GitHub permissions (`admin`, `maintain`, `push`, `triage`, `pull`) into application-specific permission levels.

- A global exception handler provides consistent error responses for GitHub API failures and unexpected application errors.

---

# Assumptions

- The configured GitHub Personal Access Token has permission to access the target organization and its repositories.

- Repository collaborators are used to determine user access.

- The organization exists and is accessible using the configured credentials.

- GitHub API rate limits are sufficient for the expected number of requests.

---

## Tech Stack

- Java 21
- Spring Boot 3
- Spring WebFlux
- WebClient
- Maven
- GitHub REST API
