package com.example.rag.controller;

import com.example.rag.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, String> payload) {
        String namespace = payload.getOrDefault("namespace", "default");
        String query = payload.get("query");
        Map<String, Object> response = new HashMap<>();
        String answer = chatService.getAnswer(namespace, query);
        response.put("answer", answer);
        response.put("snippets", chatService.getSnippets(namespace, query));
        return ResponseEntity.ok(response);
    }
}