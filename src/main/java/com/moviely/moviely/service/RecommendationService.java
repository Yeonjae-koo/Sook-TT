package com.moviely.moviely.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moviely.moviely.dto.RecommendationDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class RecommendationService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${flask.api.recommend-url}")
    private String flaskApiUrl;

    public RecommendationService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public RecommendationDto[] getRecommendations(Long userId) {
        String url = flaskApiUrl + "/recommend";

        Map<String, Long> request = new HashMap<>();
        request.put("user_id", userId);

        try {
            String response = restTemplate.postForObject(url, request, String.class);

            if (response.contains("\"error\"")) {
                Map<String, String> errorResponse = objectMapper.readValue(response, Map.class);
                throw new RuntimeException("Error from Flask server: " + errorResponse.get("error"));
            } else {
                return objectMapper.readValue(response, RecommendationDto[].class);
            }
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