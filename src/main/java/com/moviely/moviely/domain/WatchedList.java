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
public class WatchedList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long watchedListId;

    @Setter @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Setter @ManyToOne(optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    // 수정된 생성자
    protected WatchedList() {}

    private WatchedList(User user, Movie movie) {
        this.user = user;
        this.movie = movie;
    }

    public static WatchedList of(User user, Movie movie) {
        return new WatchedList(user, movie);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WatchedList watchedList)) return false;
        return watchedListId != null && Objects.equals(watchedListId, watchedList.watchedListId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(watchedListId);
    }
}