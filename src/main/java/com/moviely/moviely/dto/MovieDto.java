package com.moviely.moviely.dto;

import com.moviely.moviely.domain.Movie;
import lombok.Getter;

@Getter
public class MovieDto {
    private long movie_id;
    private String title;
    private String overview;
    private String poster_path;
    private String genre;
    private String flatrate;
    private double popularity;
    private String link;

    public MovieDto(Movie movie) {
        this.movie_id = movie.getMovie_id();
        this.title = movie.getTitle();
        this.overview = movie.getOverview();
        this.poster_path = movie.getPoster_path();
        this.genre = movie.getGenre();
        this.flatrate = movie.getFlatrate();
        this.popularity = movie.getPopularity();
        this.link = movie.getLink();
    }
}