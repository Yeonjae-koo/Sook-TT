package com.moviely.moviely.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "calendar")
public class Calendar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long calendarId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String movieTitle;
    private String movieContent;
    private LocalDateTime watchDate;

    public Calendar() {}

    private Calendar(User user, String movieTitle, String movieContent) {
        this.user = user;
        this.movieTitle = movieTitle;
        this.movieContent = movieContent;
    }

    public static Calendar of(User user, String movieTitle, String movieContent) {
        return new Calendar(user, movieTitle, movieContent);
    }
}