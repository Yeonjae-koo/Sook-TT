package com.moviely.moviely.dto;

import com.moviely.moviely.domain.AnniversaryMovie;
import lombok.Getter;

@Getter
public class AnniversaryMovieDto {
    private long movie_id;
    private String title;
    private String overview;
    private String poster_path;
    private String genre;
    private String flatrate;
    private double popularity;
    private String link;
    private String anniversary_name;


    public AnniversaryMovieDto(AnniversaryMovie anniversaryMovie) {
        this.movie_id = anniversaryMovie.getMovie_id();
        this.title = anniversaryMovie.getTitle();
        this.overview = anniversaryMovie.getOverview();
        this.poster_path = anniversaryMovie.getPoster_path();
        this.genre = anniversaryMovie.getGenre();
        this.flatrate = anniversaryMovie.getFlatrate();
        this.popularity = anniversaryMovie.getPopularity();
        this.link = anniversaryMovie.getLink();
        this.anniversary_name = anniversaryMovie.getAnniversary_name();
    }
}