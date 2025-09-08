package com.example.rag;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONObject;

public class LlmClient {

    private final HttpClient client = HttpClient.newHttpClient();
    private final String ollamaEndpoint;
    private final String model;

    public LlmClient(String endpoint, String model) {
        this.ollamaEndpoint = endpoint;
        this.model = model;
    }

    public String generate(String prompt) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("model", model);
            payload.put("prompt", prompt);
            payload.put("stream", false);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ollamaEndpoint))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject json = new JSONObject(response.body());
            return json.optString("response", "⚠️ No response from Ollama");
        } catch (Exception e) {
            e.printStackTrace();
            return "⚠️ Error calling Ollama: " + e.getMessage();
        }
    }
}