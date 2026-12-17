# CodeGuard AI

An AI-powered code review platform built using Java,
Spring Boot, PostgreSQL and Ollama.

## About the Project

I started this project to explore how AI can assist
developers in identifying bugs, security vulnerabilities
and performance issues in source code.

During initial testing, I noticed that AI models sometimes
report incorrect issues or overlook existing validation.
This led me to expand the project beyond basic AI code
review and explore ways to independently verify
AI-generated findings.

The project is currently under active development.

## Current Features

- Submit source code for AI-assisted review.
- Identify potential bugs, security vulnerabilities and
  performance issues.
- Local AI inference using Ollama and Qwen2.5-Coder.
- Modular architecture supporting multiple AI providers.
- Store and retrieve code reviews using PostgreSQL.
- Request validation and centralized exception handling.
- AI service failure handling.
- Structured AI review findings with severity classification using Ollama.
- Detailed findings containing source code evidence, explanations,
  failing scenarios and recommendations.
- Severity-wise summary and total finding count.
- Centralized structured response validation.
- Backward-compatible retrieval of previously stored reviews.
- AI inference performance monitoring.
- Structured logging of inference duration, model loading,
  token counts and generation speed.
- Handling of missing and invalid performance metrics.
- Detection and rejection of incomplete AI generation.
- Automated unit tests for performance calculations
  and response completion validation.
- AST-based Java source code parsing using JavaParser.
- Support for complete Java classes and standalone methods.
- Automatic Java source format detection and syntax validation.
- Extraction of method declarations, binary expressions,
  operators and source code positions.
- AST-based identification of division expressions.
- Automated unit tests for Java parsing and AST extraction.

An optional OpenAI provider has also been implemented
but has not yet been tested.

## Tech Stack

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Ollama (Qwen2.5-Coder 3B)
- OpenAI Java SDK
- Maven
- Postman
- JavaParser

## Architecture

```mermaid
flowchart TD
    A[Client] --> B[Review Controller]
    B --> C[Review Service]
    C --> D[AI Review Provider]
    D --> E[Ollama]
    D -. Optional .-> F[OpenAI]
    C --> G[Review Repository]
    G --> H[(PostgreSQL)]
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/reviews | Submit code for review |
| GET | /api/reviews | Retrieve all reviews |
| GET | /api/reviews/{reviewId} | Retrieve a specific review |

### Sample Request

POST `/api/reviews`

```json
{
    "language": "java",
    "code": "public int divide(int a, int b) { return a / b; }"
}
```

## Running Locally

### Prerequisites

- Java 21
- PostgreSQL
- Ollama

### Setup

1. Clone the repository.
2. Create a PostgreSQL database named `ai_code_review_db`.
3. Create a database user named `ai_code_review_app`
   with the required database and schema permissions.
4. Set the `DB_PASSWORD` environment variable.
5. Install and download the Ollama model:

```bash
ollama pull qwen2.5-coder:3b
```

6. Make sure Ollama is running.
7. Start the Spring Boot application:

```bash
./mvnw spring-boot:run
```

The API runs on `http://localhost:8080`.

## Current Challenges

During testing, the AI model successfully identified
issues such as division by zero, SQL injection and
inefficient algorithms.

However, it sometimes generates false positives, incorrect
source code evidence and misses logical boundary conditions.

I am currently exploring independent finding verification,
static code analysis and inference optimization to improve
review accuracy and response time.

## Performance Baseline

I evaluated the local Qwen2.5-Coder 3B model on five
Java code review scenarios using a MacBook Air M2
with 8 GB RAM.

### Results (December 14, 2026)

| Test Case | API Response Time | AI Inference Time | Result |
|---|---:|---:|---|
| Division by zero | 22.98s | 21.39s | Pass |
| Clean code | 1.35s | 0.80s | Pass |
| SQL injection | 13.73s | 13.41s | Partial |
| Nested loops | 31.34s | 30.72s | Partial |
| Inventory management | 22.23s | 20.48s | Fail |

- Average API response time: 18.33 seconds.
- Average AI inference time: 17.36 seconds.
- Aggregate generation speed: 9.50 tokens/second.
- Response generation accounted for 89.29% of inference time.
- Three of four predefined issues were correctly detected.

The model still struggles with logical boundary conditions,
severity classification and interpreting existing validations.

These results represent a preliminary evaluation, not a
comprehensive accuracy benchmark. An initial connection
failure was excluded from successful-request timings.

## Static Code Analysis

During AI review testing, I observed that the model sometimes
generated false positives and overlooked existing validations
in the submitted code.

To address these limitations, I started implementing an
independent static analysis engine using JavaParser.

The current implementation supports:

- Java 21 source parsing.
- Automatic detection of complete classes and standalone methods.
- Syntax validation.
- Method declaration extraction.
- Binary expression and operator extraction.
- Source code line and column identification.
- Division expression detection.

This provides the foundation for implementing deterministic
code analysis rules and independently verifying AI-generated
findings.

Vulnerability detection rules and integration with the AI
review workflow are currently under development.


## Testing

The project currently includes 36 automated unit tests.

| Test Category | Tests |
|---|---:|
| AI performance metrics and response validation | 10 |
| Java class parsing | 4 |
| Standalone method parsing | 4 |
| Automatic source format detection | 4 |
| Method extraction | 3 |
| Binary expression extraction | 4 |
| Source position extraction | 3 |
| Division expression detection | 4 |
| Total | 36 |

Run the targeted unit tests using:

```bash
./mvnw clean test -Dtest=OllamaReviewServiceTest,StaticAnalysisServiceTest
```

These tests do not require a running PostgreSQL database
or Ollama instance.

## Roadmap

- [x] Spring Boot REST API
- [x] PostgreSQL integration
- [x] Local LLM integration
- [x] Multiple AI provider architecture
- [x] Exception handling
- [x] Initial AI evaluation
- [x] Structured AI responses
- [x] AI inference performance monitoring
- [x] Performance metrics and completion validation unit tests
- [x] JavaParser integration
- [x] AST-based Java source parsing
- [x] Automatic Java source format detection
- [x] AST information extraction
- [x] Division expression detection
- [x] Static analysis foundation unit tests
- [ ] Division-by-zero risk detection
- [ ] SQL injection pattern detection
- [ ] Nested-loop detection
- [ ] Static analysis integration with AI review workflow
- [ ] AI finding verification
- [ ] Dependency vulnerability detection
- [ ] AI accuracy benchmarking
- [ ] React frontend
- [ ] Authentication and authorization
- [ ] GitHub pull request integration
- [ ] Docker and CI/CD

## Security

Database credentials and API keys are managed through
environment variables.

Submitted source code is not executed, but it is stored
in the local database along with the review results.

The application is currently intended for local
development and does not yet support authentication.

AI-generated findings should be independently reviewed.

## Author

Nikshit Suresh Nallapagari