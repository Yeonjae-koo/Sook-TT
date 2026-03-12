package com.moviely.moviely.service;

import com.moviely.moviely.domain.Movie;
import com.moviely.moviely.domain.QMovie;
import com.moviely.moviely.dto.MovieDto;
import com.moviely.moviely.repository.MovieRepository;
import com.querydsl.core.BooleanBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    @Autowired
    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public Page<MovieDto> searchMovies(String genre, String flatrate, String title, boolean popular, Pageable pageable) {
        BooleanBuilder predicate = new BooleanBuilder();

        if (title != null && !title.isEmpty()) {
            predicate.and(QMovie.movie.title.containsIgnoreCase(title));
        }
        if (genre != null && !genre.isEmpty()) {
            predicate.and(QMovie.movie.genre.containsIgnoreCase(genre));
        }
        if (flatrate != null && !flatrate.isEmpty()) {
            predicate.and(QMovie.movie.flatrate.containsIgnoreCase(flatrate));
        }

        if (popular) {
            predicate.and(QMovie.movie.popularity.gt(0));
        }

        return movieRepository.findAll(predicate, pageable)
                .map(MovieDto::new);
    }

    public Page<MovieDto> getPopularMovies(String title, String genre, String flatrate, Pageable pageable) {
        return searchMovies(genre, flatrate, title, true, pageable);
    }
}