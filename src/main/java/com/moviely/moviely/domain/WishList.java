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
@Table(name = "wish_list")
public class WishList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long wish_list_id;

    @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "movie_id", referencedColumnName = "movie_id")
    private Movie movie;

    protected WishList() {}

    private WishList(User user, Movie movie) {
        this.user = user;
        this.movie = movie;
    }

    public static WishList of(User user, Movie movie) {
        return new WishList(user, movie);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WishList wishList)) return false;
        return wish_list_id == wishList.wish_list_id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(wish_list_id);
    }
}