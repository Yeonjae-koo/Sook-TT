package com.moviely.moviely.dto;

import java.io.Serializable;

// 구글 로그인으로 진행해서 사용 안함.

/*
public record UserDto(String userEmail, String userPwd, String gender, int age) implements Serializable {
    public static UserDto of(String userEmail, String userPwd, String gender, int age) {
        return new UserDto(userEmail, userPwd, gender, age);
    }

    public UserDto() {
        this("", "", "", 0);
    }
}*/