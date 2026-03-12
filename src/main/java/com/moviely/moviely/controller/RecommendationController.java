package com.moviely.moviely.controller;

import com.moviely.moviely.dto.RecommendationDto;
import com.moviely.moviely.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RecommendationController {

    private final RecommendationService recommendationService;

    @Autowired
    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping("/recommend")
    public ResponseEntity<?> recommend(@RequestBody Map<String, Long> payload) {
        System.out.println("Payload: " + payload);
        Long userId = payload.get("user_id");

        // null인지 체크하는 부분
        if (userId == null) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "User ID is required");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            RecommendationDto[] recommendations = recommendationService.getRecommendations(userId);
            return ResponseEntity.ok(recommendations);
        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}