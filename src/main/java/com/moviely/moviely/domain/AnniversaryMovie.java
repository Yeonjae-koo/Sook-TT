package com.moviely.moviely.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@ToString
@Table(indexes = {
        @Index(columnList = "title"),
        @Index(columnList = "overview")
})
@EntityListeners(AuditingEntityListener.class)
@Entity
public class AnniversaryMovie {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long movie_id;

    @Setter @Column(nullable = false)
    private String title;

    @Setter @Column(nullable = false, length = 1000)
    private String overview;

    @Setter @Column(nullable = false, length = 200)
    private String poster_path;

    @Setter private LocalDate release_date;
    @Setter private int run_time;

    @Setter private String genre;
    @Setter private String production_countries;

    @Setter private int vote_count;
    @Setter private double vote_average;

    @Setter private String flatrate;

    @Setter private double popularity;
    @Setter @Column(nullable = false, length = 200)
    private String link;

    @Setter @Column(nullable = false, length = 100)
    private String anniversary_name;

    protected AnniversaryMovie() {}

    private AnniversaryMovie(String title, String overview, String poster_path, LocalDate release_date, int run_time, String genre,
                             String production_countries, int vote_count, double vote_average, String flatrate, String link,
                             double popularity, String anniversary_name) {
        this.title = title;
        this.overview = overview;
        this.poster_path = poster_path;
        this.release_date = release_date;
        this.run_time = run_time;
        this.genre = genre;
        this.production_countries = production_countries;
        this.vote_count = vote_count;
        this.vote_average = vote_average;
        this.flatrate = flatrate;
        this.link = link;
        this.popularity = popularity;
        this.anniversary_name = anniversary_name;
    }

    public static AnniversaryMovie of(String title, String overview, String poster_path, LocalDate release_date, int run_time, String genre,
                                      String production_countries, int vote_count, double vote_average, String flatrate, String link,
                                      double popularity, String anniversary_name) {
        return new AnniversaryMovie(title, overview, poster_path, release_date, run_time, genre, production_countries, vote_count, vote_average,
                flatrate, link, popularity, anniversary_name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AnniversaryMovie that)) return false;
        return movie_id == that.movie_id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(movie_id);
    }
}