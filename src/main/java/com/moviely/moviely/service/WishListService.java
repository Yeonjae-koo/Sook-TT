package com.moviely.moviely.service;

import com.moviely.moviely.domain.Movie;
import com.moviely.moviely.domain.User;
import com.moviely.moviely.domain.WishList;
import com.moviely.moviely.dto.WishListDto;
import com.moviely.moviely.repository.MovieRepository;
import com.moviely.moviely.repository.UserRepository;
import com.moviely.moviely.repository.WishListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WishListService {
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final WishListRepository wishListRepository;

    @Autowired
    public WishListService(UserRepository userRepository, MovieRepository movieRepository, WishListRepository wishListRepository) {
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
        this.wishListRepository = wishListRepository;
    }

    @Transactional
    public void addMovieToWish(WishListDto wishListDto) {
        validateWishListDto(wishListDto);

        User user = findUserById(wishListDto.getUserId());
        Movie movie = findMovieById(wishListDto.getMovieId());

        WishList wishList = WishList.of(user, movie);
        wishListRepository.save(wishList);
    }

    private void validateWishListDto(WishListDto wishListDto) {
        if (wishListDto.getUserId() == null || wishListDto.getMovieId() == null) {
            throw new IllegalArgumentException("User ID and Movie ID must not be null");
        }
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid user ID"));
    }

    private Movie findMovieById(Long movieId) {
        return movieRepository.findById(movieId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid movie ID"));
    }

    @Transactional(readOnly = true)
    public List<WishListDto> getWishMovies(Long userId) {
        return wishListRepository.findByUserId(userId).stream()
                .map(wishList -> new WishListDto(wishList.getUser().getId(), wishList.getMovie().getMovie_id()))
                .collect(Collectors.toList());
    }
}