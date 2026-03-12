package com.moviely.moviely.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RecommendationDto {
    @JsonProperty("movie_id")
    private Long movieId;

    private String title;

    private String genre;

    @JsonProperty("release_date")
    private String releaseDate;

    @JsonProperty("weighted_average")
    private Double weightedAverage;

    @JsonProperty("Hybrid_Score")
    private Double hybridScore;

    private String overview;

    @JsonProperty("poster_path")
    private String posterPath;

    @JsonProperty("flatrate")
    private String flatrate;  // 새로운 필드 추가

    public Long getMovieId() {
        return movieId;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    public Double getWeightedAverage() {
        return weightedAverage;
    }

    public void setWeightedAverage(Double weightedAverage) {
        this.weightedAverage = weightedAverage;
    }

    public Double getHybridScore() {
        return hybridScore;
    }

    public void setHybridScore(Double hybridScore) {
        this.hybridScore = hybridScore;
    }

    public String getOverview() {
        return overview;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    public String getFlatrate() {
        return flatrate;
    }

    public void setFlatrate(String flatrate) {
        this.flatrate = flatrate;
    }
}