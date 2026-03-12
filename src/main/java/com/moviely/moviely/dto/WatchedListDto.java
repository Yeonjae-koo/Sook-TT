package com.moviely.moviely.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

public class WatchedListDto implements Serializable {
    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("movie_id")
    private Long movieId;

    public WatchedListDto() {}

    public WatchedListDto(Long userId, Long movieId) {
        this.userId = userId;
        this.movieId = movieId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getMovieId() {
        return movieId;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }
}