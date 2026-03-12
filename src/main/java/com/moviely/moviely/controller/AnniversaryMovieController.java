package com.moviely.moviely.controller;

import com.moviely.moviely.dto.AnniversaryMovieDto;
import com.moviely.moviely.service.AnniversaryMovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.NoResultException;

@RequestMapping("/api")
@RestController
public class AnniversaryMovieController {

    private static final Logger logger = LoggerFactory.getLogger(AnniversaryMovieController.class);
    private final AnniversaryMovieService anniversaryMovieService;

    @Autowired
    public AnniversaryMovieController(AnniversaryMovieService anniversaryMovieService) {
        this.anniversaryMovieService = anniversaryMovieService;
    }

    @GetMapping("/anniversary")
    public ResponseEntity<?> getAllMovies(@RequestParam(required = false) String genre,
                                          @RequestParam(required = false) String flatrate,
                                          @RequestParam(required = false) String title,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        try {
            Page<AnniversaryMovieDto> movies = anniversaryMovieService.searchMovies(genre, flatrate, title, pageable);
            return ResponseEntity.ok(movies);
        } catch (NoResultException e) {
            logger.error("No movies found", e);
            return ResponseEntity.status(404).body("No movies found");
        } catch (Exception e) {
            logger.error("Internal server error", e);
            return ResponseEntity.status(500).body("Internal server error");
        }
    }
}