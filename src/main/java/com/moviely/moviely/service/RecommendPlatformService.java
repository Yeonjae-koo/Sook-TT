package com.moviely.moviely.service;

import com.moviely.moviely.dto.RecommendationPlatformDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class RecommendPlatformService {

    private final RestTemplate restTemplate;

    @Value("${flask.api.platform-url}")
    private String flaskApiUrl;

    public RecommendPlatformService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public RecommendationPlatformDto getRecommendations(Long userId) {
        String url = flaskApiUrl + "/recommend_platform";

        Map<String, Long> request = new HashMap<>();
        request.put("user_id", userId);

        try {
            return restTemplate.postForObject(url, request, RecommendationPlatformDto.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 404) {
                throw new RuntimeException("No recommendations available for user " + userId, e);
            }
            throw new RuntimeException("Failed to get recommendations from Flask server", e);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to get recommendations from Flask server", e);
        }
    }
}