package com.moviely.moviely.dto;

public class UserRatingDto {

    private Long user_id;
    private Long movie_id;
    private float rating;

    public UserRatingDto() {
    }

    public UserRatingDto(Long user_id, Long movie_id, float rating) {
        this.user_id = user_id;
        this.movie_id = movie_id;
        this.rating = rating;
    }

    public Long getUser_id() {
        return user_id;
    }

    public void setUser_id(Long user_id) {
        this.user_id = user_id;
    }

    public Long getMovie_id() {
        return movie_id;
    }

    public void setMovie_id(Long movie_id) {
        this.movie_id = movie_id;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    @Override
    public String toString() {
        return "UserRatingDto{" +
                "user_id=" + user_id +
                ", movie_id=" + movie_id +
                ", rating=" + rating +
                '}';
    }
}