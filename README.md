# GitHub Access Report Service

This is a Spring Boot service that connects to GitHub, fetches repositories for an organization, finds who has access to them, and generates a structured report mapping users to their repositories.

---

## 1. How Authentication is Configured

You can configure authentication in one of two ways:

### Option A: Edit `application.properties` directly (Easiest)

Open `src/main/resources/application.properties` and replace the values directly:

```properties
github.org=your-organization-name
github.token=github_pat_your_token_here
```

### Option B: Use Environment Variables

If you prefer not to commit secrets to the file, keep the placeholders:

```properties
github.org=${GITHUB_ORG}
github.token=${GITHUB_TOKEN}
```

And set the variables in your terminal before running:

**On Windows (Command Prompt):**

```cmd
set GITHUB_ORG=your-organization-name
set GITHUB_TOKEN=github_pat_your_token_here
```

**On Windows (PowerShell):**

```powershell
$env:GITHUB_ORG="your-organization-name"
$env:GITHUB_TOKEN="github_pat_your_token_here"
```

**On Linux/macOS:**

```bash
export GITHUB_ORG="your-organization-name"
export GITHUB_TOKEN="github_pat_your_token_here"
```

---

## 2. How to Run the Project

You can compile and run the project using the provided Maven wrapper (`mvnw`).

### Prerequisites

- JDK 21 or higher installed.

### Steps to Run

1. Open your terminal.
2. Set the environment variables (see section above).
3. Run the commands for your operating system:

**On Windows (Command Prompt):**

```cmd
# Package the project
mvnw clean package

# Start the Spring Boot server
mvnw spring-boot:run
```

**On Windows (PowerShell):**

```powershell
# Package the project
.\mvnw clean package

# Start the Spring Boot server
.\mvnw spring-boot:run
```

**On Linux/macOS:**

```bash
# Package the project
./mvnw clean package

# Start the Spring Boot server
./mvnw spring-boot:run
```

The application will start running on port `8080` (http://localhost:8080).

---

## 3. How to Call the API Endpoint

Once the server is running, you can call the API to generate the access report.

### Generate Access Report

- **Endpoint**: `GET http://localhost:8080/api/report`
- **Optional Query Parameter**: `org` (e.g. `?org=another-org`) - overrides the default organization.
- **Curl Command**:
  ```bash
  curl -X GET "http://localhost:8080/api/report"
  ```

### Example Response

```json
[
  {
    "username": "developer-one",
    "repositories": [
      {
        "repositoryName": "backend-service",
        "permission": "ADMIN"
      },
      {
        "repositoryName": "frontend-ui",
        "permission": "WRITE"
      }
    ]
  },
  {
    "username": "developer-two",
    "repositories": [
      {
        "repositoryName": "backend-service",
        "permission": "READ"
      }
    ]
  }
]
```

### Swagger UI (Interactive API Documentation)
* **Endpoint**: `http://localhost:8080/swagger-ui/index.html`
* **Description**: You can access this URL in your browser once the server is running to view interactive API schemas and test the endpoints directly.

---

## 4. Assumptions & Design Decisions

- **Virtual Threads for Scale**: Used Java 21 virtual threads (`Executors.newVirtualThreadPerTaskExecutor()`) to fetch collaborators for repositories in parallel. This avoids blocking standard thread pools and keeps response times fast when dealing with 100+ repositories.
- **Full Pagination Support**: GitHub API limits responses to 30 items by default. I added pagination loops (`per_page=100`) to ensure all repos and collaborators are fetched correctly for larger organizations (100+ repos, 1000+ users).
- **Fault Isolation**: If fetching collaborators fails for one repository (e.g., due to permission or networking issues), the service catches the error and proceeds with the remaining repositories instead of failing the entire report.
- **Permission Mapping**: Simplified the standard GitHub permissions down to three main types: `ADMIN`, `WRITE`, and `READ` (where `ADMIN` > `WRITE` > `READ`).
