package com.example.aicodereview.service;
import com.example.aicodereview.exception.AiReviewException;
import com.example.aicodereview.dto.AiReviewResult;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.core.JacksonException;

@Service
@ConditionalOnProperty(name="ai.provider", havingValue = "ollama")
public class OllamaReviewService implements AiReviewProvider {

    private final RestClient restClient;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public OllamaReviewService(){

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(180));

        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:11434")
                .requestFactory(factory)
                .build();
    }

    @Override
    public String analyzeCode(String language, String code) {
        String prompt = """
                Review the following %s source code.
                
                Identify:
                - Logic bugs and runtime errors.
                - Security vulnerabilities.
                - Significant performance problems.
                - Meaningful maintainability issues.
                
                For each finding:
                - Quote the exact problematic source code as evidence.
                - Explain why it is a problem.
                - Provide a concrete failing scenario or negative impact.
                - Recommend a minimal correction.
                - Assign severity based on impact.
                
                Check existing validations before reporting issues.
                Avoid duplicate and speculative findings.
                Return JSON matching the provided schema.
                Return an empty findings array if no issues are found.
                
                --- BEGIN SOURCE CODE ---
                %s
                --- END SOURCE CODE ---

                """.formatted(language, code);

        Map<String, Object> requestBody = Map.of(
                "model", "qwen2.5-coder:3b", "system", "You are a helpful assistant.",
                "prompt", prompt,
                "stream", false,
                "format", buildReviewSchema(),
                "options", Map.of(
                        "temperature",0.1,
                        "top_p",0.9,
                        "top_k",20,
                        "num_predict", 1024,
                        "num_ctx",4096)
        );

        try {
            OllamaResponse response = restClient.post()
                    .uri("/api/generate")
                    .body(requestBody)
                    .retrieve()
                    .body(OllamaResponse.class);

            if (response == null || response.response() == null || response.response().isBlank()) {
                throw new AiReviewException("Ollama returned an empty review text");
            }

            // Integrating the JSON parser.
            AiReviewResult reviewResult = parseReviewResult(response.response());
            return jsonMapper.writeValueAsString(reviewResult);

        } catch (ResourceAccessException e){
            throw new AiReviewException("Unable to connect to Ollama or request timed out",e);
        } catch (RestClientException e){
            throw new AiReviewException("Failed to process the Ollama response",e);
        }

    }

    private Map<String, Object> buildReviewSchema(){
        return Map.of(
                "type", "object",
                "properties",Map.of(
                        "findings", Map.of(
                                "type","array",
                                "items",Map.of(
                                        "type","object",
                                        "properties", Map.of(
                                            "title", Map.of("type","string"),
                                            "severity",Map.of(
                                                    "type","string",
                                                    "enum", List.of(
                                                            "HIGH","MEDIUM",
                                                            "LOW","INFO"
                                                    )
                                            ),
                                            "evidence", Map.of("type","string"),
                                            "explanation",Map.of("type","string"),
                                            "failingScenario",Map.of("type","string"),
                                            "recommendation",Map.of("type","string")
                                    ),
                                        "required", List.of(
                                            "title","severity","evidence","explanation",
                                                "failingScenario","recommendation"
                                    ),
                                        "additionalProperties",false
                                )
                        )
                ),
                "required", List.of("findings"),
                "additionalProperties",false
        );
    }

     private AiReviewResult parseReviewResult(String rawResponse){
         try {
             AiReviewResult result = jsonMapper.readValue(
                     rawResponse, AiReviewResult.class
             );

             if (result == null || result.findings() == null) {
                 throw new AiReviewException(
                         "AI response is missing the findings array."
                 );
             }

             if (!result.hasCompleteFindings()) {
                 throw new AiReviewException(
                         "AI response contains an incomplete finding."
                 );
             }

             return result;

         } catch (JacksonException ex) {
             throw new AiReviewException(
                     "AI returned an invalid structured response.", ex
             );
         }
     }

    public record OllamaResponse(String response){

    }
}
