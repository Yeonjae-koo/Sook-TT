package com.moviely.moviely.repository;

import com.moviely.moviely.domain.AnniversaryMovie;
import com.moviely.moviely.domain.QAnniversaryMovie;
import com.querydsl.core.types.dsl.StringExpression;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource
public interface AnniversaryMovieRepository extends
        JpaRepository<AnniversaryMovie, Long>,
        QuerydslPredicateExecutor<AnniversaryMovie>,
        QuerydslBinderCustomizer<QAnniversaryMovie> {

    @Override
    default void customize(QuerydslBindings bindings, QAnniversaryMovie root) {
        bindings.excludeUnlistedProperties(true);
        bindings.including(root.title, root.overview, root.flatrate, root.genre);
        bindings.bind(root.title).first(StringExpression::containsIgnoreCase);
        bindings.bind(root.overview).first(StringExpression::containsIgnoreCase);
        bindings.bind(root.flatrate).first(StringExpression::containsIgnoreCase);
        bindings.bind(root.genre).first(StringExpression::containsIgnoreCase);
    }
}