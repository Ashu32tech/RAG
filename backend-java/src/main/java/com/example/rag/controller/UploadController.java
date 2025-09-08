package com.example.rag.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
public class UploadController {

    private final WebClient webClient;

    public UploadController(@Value("${faiss.service.url}") String faissUrl) {
        this.webClient = WebClient.builder().baseUrl(faissUrl).build();
    }

    @PostMapping("/upload")
    public Mono<ResponseEntity<String>> uploadFile(@RequestParam("namespace") String namespace,
                                                   @RequestParam("file") MultipartFile file) {
        return webClient.post()
                .uri("/parse-and-store?namespace=" + namespace)
                .bodyValue(file.getResource())
                .retrieve()
                .bodyToMono(String.class)
                .map(s -> ResponseEntity.ok("File uploaded and processed"));
    }
}