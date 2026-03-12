package com.moviely.moviely.repository;

import com.moviely.moviely.domain.WatchedList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;

@RepositoryRestResource
public interface WatchedListRepository extends JpaRepository<WatchedList, Long> {
    List<WatchedList> findByUserId(Long userId);
}