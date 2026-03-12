package com.moviely.moviely.controller;

import com.moviely.moviely.dto.RecommendationPlatformDto;
import com.moviely.moviely.service.RecommendPlatformService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class RecommendPlatformController {

    private final RecommendPlatformService recommendPlatformService;

    @Autowired
    public RecommendPlatformController(RecommendPlatformService recommendPlatformService) {
        this.recommendPlatformService = recommendPlatformService;
    }

    @PostMapping("/recommend_platform")
    public RecommendationPlatformDto recommend(@RequestBody Map<String, Long> request) {
        Long userId = request.get("user_id");
        RecommendationPlatformDto dto = recommendPlatformService.getRecommendations(userId);
        return dto;
    }
}