package com.moviely.moviely.domain;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Objects;

@Getter
@ToString
@EntityListeners(AuditingEntityListener.class)
@Entity
public class User_rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long rating_id;

    @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "movie_id")
    private Movie movie;

    @Setter
    private float rating;

    protected User_rating() {
    }

    private User_rating(User user, Movie movie, float rating) {
        this.user = user;
        this.movie = movie;
        this.rating = rating;
    }

    public static User_rating of(User user, Movie movie, float rating) {
        return new User_rating(user, movie, rating);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User_rating that)) return false;
        return rating_id == that.rating_id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rating_id);
    }
}