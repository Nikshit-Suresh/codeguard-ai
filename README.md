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

## Testing

Implemented 10 passing JUnit tests covering performance
metric calculations, missing and invalid values,
and AI response completion validation.

Run the unit tests:

    ./mvnw clean test -Dtest=OllamaReviewServiceTest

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
- [ ] Static code analysis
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