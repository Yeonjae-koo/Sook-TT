package com.moviely.moviely.service;

import com.moviely.moviely.domain.Movie;
import com.moviely.moviely.domain.User;
import com.moviely.moviely.domain.WatchedList;
import com.moviely.moviely.dto.WatchedListDto;
import com.moviely.moviely.repository.MovieRepository;
import com.moviely.moviely.repository.UserRepository;
import com.moviely.moviely.repository.WatchedListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WatchedListService {
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final WatchedListRepository watchedListRepository;

    @Autowired
    public WatchedListService(UserRepository userRepository, MovieRepository movieRepository, WatchedListRepository watchedListRepository) {
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
        this.watchedListRepository = watchedListRepository;
    }

    @Transactional
    public void addMovieToWatched(WatchedListDto watchedListDto) {
        if (watchedListDto.getUserId() == null || watchedListDto.getMovieId() == null) {
            throw new IllegalArgumentException("User ID and Movie ID must not be null");
        }
        User user = userRepository.findById(watchedListDto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid user ID"));
        Movie movie = movieRepository.findById(watchedListDto.getMovieId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid movie ID"));

        WatchedList watchedList = WatchedList.of(user, movie);
        watchedListRepository.save(watchedList);
    }

    @Transactional(readOnly = true)
    public List<WatchedListDto> getWatchedMovies(Long userId) {
        return watchedListRepository.findByUserId(userId).stream()
                .map(watchedList -> new WatchedListDto(watchedList.getUser().getId(), watchedList.getMovie().getMovie_id()))
                .collect(Collectors.toList());
    }
}