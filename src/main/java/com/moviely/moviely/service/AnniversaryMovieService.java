package com.moviely.moviely.service;

import com.moviely.moviely.domain.AnniversaryMovie;
import com.moviely.moviely.domain.QAnniversaryMovie;
import com.moviely.moviely.dto.AnniversaryMovieDto;
import com.moviely.moviely.repository.AnniversaryMovieRepository;
import com.querydsl.core.types.dsl.BooleanExpression;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.NoResultException;

@RequiredArgsConstructor
@Transactional
@Service
public class AnniversaryMovieService {
    private static final Logger logger = LoggerFactory.getLogger(MovieService.class);
    private final AnniversaryMovieRepository anniversaryMovieRepository;

    @Transactional(readOnly = true)
    public Page<AnniversaryMovieDto> searchMovies(String genre, String flatrate, String title, Pageable pageable) {
        QAnniversaryMovie qAnniversaryMovie = QAnniversaryMovie.anniversaryMovie;

        BooleanExpression predicate = qAnniversaryMovie.isNotNull();
        if (genre != null && !genre.isEmpty()) {
            predicate = predicate.and(qAnniversaryMovie.genre.containsIgnoreCase(genre));
        }
        if (flatrate != null && !flatrate.isEmpty()) {
            predicate = predicate.and(qAnniversaryMovie.flatrate.containsIgnoreCase(flatrate));
        }
        if (title != null && !title.isEmpty()) {
            predicate = predicate.and(qAnniversaryMovie.title.containsIgnoreCase(title));
        }

        return anniversaryMovieRepository.findAll(predicate, pageable)
                .map(AnniversaryMovieDto::new);
    }

    @Transactional(readOnly = true)
    public AnniversaryMovieDto searchMovie(long id) {
        try {
            AnniversaryMovie anniversaryMovie = anniversaryMovieRepository.findById(id).orElseThrow(() -> new NoResultException("Movie not found"));
            return new AnniversaryMovieDto(anniversaryMovie);
        } catch (NoResultException e) {
            logger.error("Movie not found with id: {}", id, e);
            throw new RuntimeException("Movie not found", e);
        } catch (Exception e) {
            logger.error("An error occurred while searching for movie with id: {}", id, e);
            throw new RuntimeException("An error occurred while searching for movie", e);
        }
    }
}