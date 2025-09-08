package com.example.rag.service;

import com.example.rag.LlmClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;

@Service
public class ChatService {

    private final WebClient faissClient;
    private final LlmClient llmClient;

    public ChatService(@Value("${faiss.service.url}") String faissUrl,
                       @Value("${ollama.url}") String ollamaUrl,
                       @Value("${ollama.model}") String ollamaModel) {
        this.faissClient = WebClient.builder().baseUrl(faissUrl).build();
        this.llmClient = new LlmClient(ollamaUrl, ollamaModel);
    }

    public String getAnswer(String namespace, String query) {
        Map<String, String> req = new HashMap<>();
        req.put("namespace", namespace);
        req.put("query", query);
        Map result = faissClient.post().uri("/search").bodyValue(req).retrieve().bodyToMono(Map.class).block();
        List<Map> hits = (List<Map>) result.getOrDefault("hits", Collections.emptyList());

        StringBuilder context = new StringBuilder();
        for (Map h : hits) {
            context.append(h.get("text")).append("\n");
        }

        String prompt = "Answer the question using the context below:\n\n" + context.toString() + "\nQuestion: " + query;
        return llmClient.generate(prompt);
    }

    public List<Map> getSnippets(String namespace, String query) {
        Map<String, String> req = new HashMap<>();
        req.put("namespace", namespace);
        req.put("query", query);
        Map result = faissClient.post().uri("/search").bodyValue(req).retrieve().bodyToMono(Map.class).block();
        return (List<Map>) result.getOrDefault("hits", Collections.emptyList());
    }
}