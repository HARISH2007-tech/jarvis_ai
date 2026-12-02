package com.raj.jarvis;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ChatController {
  private final RestClient client = RestClient.create();
  private final ObjectMapper mapper;
  @Value("${AI_API_KEY:}") private String apiKey;
  @Value("${AI_MODEL:gpt-4.1-mini}") private String model;
  @Value("${AI_API_URL:https://api.openai.com/v1/responses}") private String apiUrl;

  public ChatController(ObjectMapper mapper) { this.mapper = mapper; }

  @GetMapping("/health")
  public Map<String, Object> health() {
    return Map.of("status", "ok", "assistant", "JARVIS", "aiConfigured", !apiKey.isBlank());
  }

  @PostMapping("/chat")
  public ResponseEntity<Map<String, String>> chat(@RequestBody ChatRequest request) {
    String message = request.message() == null ? "" : request.message().trim();
    if (message.isEmpty()) return ResponseEntity.badRequest().body(Map.of("reply", "Please enter a message."));
    if (message.length() > 8000) return ResponseEntity.badRequest().body(Map.of("reply", "Please keep your message under 8,000 characters."));
    if (apiKey.isBlank()) return ResponseEntity.ok(Map.of("reply", "My AI connection is not configured yet. Add AI_API_KEY in your hosting service's environment settings, then redeploy."));
    try {
      Map<String, Object> payload = new LinkedHashMap<>();
      payload.put("model", model);
      payload.put("instructions", "You are JARVIS, a helpful, respectful personal AI assistant. Keep answers clear and useful. Do not claim to control devices or perform actions you have not actually performed.");
      payload.put("input", message);
      String raw = client.post().uri(apiUrl).contentType(MediaType.APPLICATION_JSON)
          .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
          .body(payload).retrieve().body(String.class);
      JsonNode root = mapper.readTree(raw);
      StringBuilder answer = new StringBuilder();
      JsonNode output = root.path("output");
      for (JsonNode item : output) {
        for (JsonNode content : item.path("content")) {
          if (content.hasNonNull("text")) {
            if (!answer.isEmpty()) answer.append("\n");
            answer.append(content.path("text").asText());
          }
        }
      }
      if (answer.isEmpty()) answer.append("I couldn't generate a response. Please try again.");
      return ResponseEntity.ok(Map.of("reply", answer.toString()));
    } catch (Exception ex) {
      return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("reply", "I couldn't reach the AI service. Check the server's AI configuration and try again."));
    }
  }

  public record ChatRequest(String message) {}
}
