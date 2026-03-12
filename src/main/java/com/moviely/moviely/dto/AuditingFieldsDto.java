package com.moviely.moviely.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public record AuditingFieldsDto(
        LocalDateTime watch_date, LocalDateTime created_at, String created_by
) implements Serializable {
    public static AuditingFieldsDto of(
            LocalDateTime watchDate, LocalDateTime createdAt, String createdBy
    ){
        return new AuditingFieldsDto(watchDate, createdAt, createdBy);
    }
}