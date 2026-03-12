package com.moviely.moviely.service;

import com.moviely.moviely.domain.Movie;
import com.moviely.moviely.domain.User;
import com.moviely.moviely.domain.User_rating;
import com.moviely.moviely.dto.UserRatingDto;
import com.moviely.moviely.repository.MovieRepository;
import com.moviely.moviely.repository.UserRatingRepository;
import com.moviely.moviely.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingService {

    private final UserRatingRepository userRatingRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;

    @Autowired
    public RatingService(UserRatingRepository userRatingRepository, UserRepository userRepository, MovieRepository movieRepository) {
        this.userRatingRepository = userRatingRepository;
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
    }

    public void saveRating(UserRatingDto ratingDto) {
        if (ratingDto.getUser_id() == null || ratingDto.getMovie_id() == null) {
            throw new IllegalArgumentException("User ID and Movie ID must not be null");
        }

        User user = userRepository.findById(ratingDto.getUser_id())
                .orElseThrow(() -> new IllegalArgumentException("Invalid user ID"));
        Movie movie = movieRepository.findById(ratingDto.getMovie_id())
                .orElseThrow(() -> new IllegalArgumentException("Invalid movie ID"));

        User_rating rating = User_rating.of(user, movie, ratingDto.getRating());
        userRatingRepository.save(rating);
    }

    public List<UserRatingDto> getRatingsForMovie(Long movieId) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid movie ID"));

        List<User_rating> ratings = userRatingRepository.findByMovie(movie);
        return ratings.stream()
                .map(rating -> new UserRatingDto(rating.getUser().getId(), rating.getMovie().getMovie_id(), rating.getRating()))
                .collect(Collectors.toList());
    }

    public List<UserRatingDto> getRatingsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user ID"));

        List<User_rating> ratings = userRatingRepository.findByUser(user);
        return ratings.stream()
                .map(rating -> new UserRatingDto(rating.getUser().getId(), rating.getMovie().getMovie_id(), rating.getRating()))
                .collect(Collectors.toList());
    }
}