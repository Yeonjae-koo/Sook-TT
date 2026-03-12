package com.moviely.moviely.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RecommendationPlatformDto {

    @JsonProperty("추천 장르")
    private String genre;

    @JsonProperty("추천 플랫폼")
    private String platform;

    public RecommendationPlatformDto() {}

    public RecommendationPlatformDto(String genre, String platform) {
        this.genre = genre;
        this.platform = platform;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }
}