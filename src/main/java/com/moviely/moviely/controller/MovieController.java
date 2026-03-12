package com.moviely.moviely.controller;

import com.moviely.moviely.dto.MovieDto;
import com.moviely.moviely.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequestMapping("/api/movies")
@RestController
public class MovieController {

    private static final Logger logger = LoggerFactory.getLogger(MovieController.class);
    private final MovieService movieService;

    @Autowired
    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ResponseEntity<?> getMovies(@RequestParam(required = false) String genre,
                                       @RequestParam(required = false) String flatrate,
                                       @RequestParam(required = false) String title,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size,
                                       @RequestParam(defaultValue = "false") boolean popular) {
        Sort sort = Sort.by(Sort.Direction.DESC, "popularity");
        Pageable pageable = PageRequest.of(page, size, sort);

        try {
            Page<MovieDto> movies = movieService.searchMovies(genre, flatrate, title, popular, pageable);
            return ResponseEntity.ok(movies);
        } catch (Exception e) {
            logger.error("An error occurred while fetching movies", e);
            return ResponseEntity.status(500).body("Internal server error");
        }
    }
}