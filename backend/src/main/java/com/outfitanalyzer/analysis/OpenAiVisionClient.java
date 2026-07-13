package com.outfitanalyzer.analysis;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@ConditionalOnProperty(name = "app.ai.provider", havingValue = "openai")
public class OpenAiVisionClient implements OutfitVisionClient {
    private static final String PROMPT = """
            Describe only the visible clothing and accessories in this image.
            If an item is not visible, return "not visible" instead of guessing.
            Return only JSON with this exact shape:
            {
              "top_description": "",
              "bottom_description": "",
              "shoes_description": "",
              "outerwear_description": "",
              "accessories_description": "",
              "colors": "",
              "style_summary": "",
              "confidence_notes": ""
            }
            """;

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String apiKey;
    private final String model;

    public OpenAiVisionClient(
            ObjectMapper objectMapper,
            @Value("${app.ai.api-key}") String apiKey,
            @Value("${app.ai.model}") String model
    ) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
        this.apiKey = apiKey;
        this.model = model;
    }

    public AiVisionResult analyze(Path imagePath, String contentType) {
        if (!StringUtils.hasText(apiKey)) {
            OutfitDescription description = OutfitDescription.empty("AI_API_KEY is not configured. Set it to enable live vision analysis.");
            return new AiVisionResult(description, toJson(description));
        }

        try {
            String imageBase64 = Base64.getEncoder().encodeToString(Files.readAllBytes(imagePath));
            String body = objectMapper.writeValueAsString(Map.of(
                    "model", model,
                    "response_format", Map.of("type", "json_object"),
                    "messages", new Object[] {
                            Map.of(
                                    "role", "user",
                                    "content", new Object[] {
                                            Map.of("type", "text", "text", PROMPT),
                                            Map.of(
                                                    "type", "image_url",
                                                    "image_url", Map.of("url", "data:" + contentType + ";base64," + imageBase64)
                                            )
                                    }
                            )
                    }
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                    .timeout(Duration.ofSeconds(90))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("AI vision API returned HTTP " + response.statusCode() + ": " + response.body());
            }

            JsonNode root = objectMapper.readTree(response.body());
            String content = root.path("choices").path(0).path("message").path("content").asText();
            OutfitDescription description = objectMapper.readValue(content, OutfitDescription.class);
            return new AiVisionResult(description, response.body());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not parse AI vision response.", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("AI vision request was interrupted.", exception);
        }
    }

    private String toJson(OutfitDescription description) {
        try {
            return objectMapper.writeValueAsString(description);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not serialize analysis fallback.", exception);
        }
    }
}
