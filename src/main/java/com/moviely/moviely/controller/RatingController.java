package com.moviely.moviely.controller;

import com.moviely.moviely.dto.UserRatingDto;
import com.moviely.moviely.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ratings")
public class RatingController {

    private final RatingService ratingService;

    @Autowired
    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> submitRating(@RequestBody UserRatingDto ratingDto) {
        Map<String, String> response = new HashMap<>();
        try {
            ratingService.saveRating(ratingDto);
            response.put("message", "Rating submitted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/{movieId}")
    public ResponseEntity<List<UserRatingDto>> getRatingsForMovie(@PathVariable Long movieId) {
        try {
            List<UserRatingDto> ratings = ratingService.getRatingsForMovie(movieId);
            return ResponseEntity.ok(ratings);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserRatingDto>> getRatingsByUser(@PathVariable Long userId) {
        try {
            List<UserRatingDto> ratings = ratingService.getRatingsByUser(userId);
            return ResponseEntity.ok(ratings);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}