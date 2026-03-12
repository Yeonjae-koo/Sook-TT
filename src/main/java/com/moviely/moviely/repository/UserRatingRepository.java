package com.moviely.moviely.repository;

import com.moviely.moviely.domain.Movie;
import com.moviely.moviely.domain.User;
import com.moviely.moviely.domain.User_rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRatingRepository extends JpaRepository<User_rating, Long> {

    List<User_rating> findByMovie(Movie movie);

    List<User_rating> findByUser(User user);
}