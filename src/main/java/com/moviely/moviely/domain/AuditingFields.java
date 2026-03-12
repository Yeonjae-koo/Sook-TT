package com.moviely.moviely.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter
@ToString
@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
public abstract class AuditingFields {
 //abstract 더함 - 엔티티에서 상속을 사용해야하는 목적에 더 잘맞게 abstract 키워드 추가

 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
 @CreatedDate
 private LocalDateTime watch_date;
 @CreatedDate @Column(updatable = false)
 private LocalDateTime created_at;
 @CreatedBy @Column(updatable = false)
 private String created_by;

 public void setWatchDate(LocalDateTime watch_date){
  this.watch_date = watch_date;
 }

}