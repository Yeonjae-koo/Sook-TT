package com.moviely.moviely.repository;

import com.moviely.moviely.domain.Movie;
import com.moviely.moviely.domain.QMovie;
import com.querydsl.core.types.dsl.StringExpression;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RepositoryRestResource
public interface MovieRepository extends
        JpaRepository<Movie, Long>,
        QuerydslPredicateExecutor<Movie>,
        QuerydslBinderCustomizer<QMovie> {

    @Override
    default void customize(QuerydslBindings bindings, QMovie root) {
        bindings.excludeUnlistedProperties(true);
        bindings.including(root.title, root.overview, root.flatrate, root.genre);
        bindings.bind(root.title).first(StringExpression::containsIgnoreCase);
        bindings.bind(root.overview).first(StringExpression::containsIgnoreCase);
        bindings.bind(root.flatrate).first(StringExpression::containsIgnoreCase);
        bindings.bind(root.genre).first(StringExpression::containsIgnoreCase);
    }

    Page<Movie> findAllByOrderByPopularityDesc(Pageable pageable);

    Page<Movie> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    Page<Movie> findByGenreContainingIgnoreCaseAndFlatrateContainingIgnoreCase(String genre, String flatrate, Pageable pageable);
}