package com.moviely.moviely.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public record CalendarDto(Long calendar_id, Long user_id, String movie_title, String movie_content,
                          @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'") LocalDateTime watch_date) {

    public static CalendarDto of(Long calendarId, Long userId, String movieTitle, String movieContent, LocalDateTime watchDate) {
        return new CalendarDto(calendarId, userId, movieTitle, movieContent, watchDate);
    }
}