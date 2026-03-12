/*package com.moviely.moviely.config;

import com.moviely.moviely.repository.UserRepository;
import com.moviely.moviely.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Disabled
@SpringBootTest
@AutoConfigureMockMvc
public class TestSecurityConfig {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void init(){
        UserCreateForm userCreateForm = new UserCreateForm();
        userCreateForm.setUser_email("1234@gmail.com");
        userCreateForm.setUser_pwd("1234");
    }

    @Test
    @DisplayName("ID 로그인: 성공")
    void testLoginSuccess() throws Exception {
        // 테스트 구현 내용
        mockMvc.perform(post("/login").param("email", "1234@gmail.com").param("password", "1234"))
                .andExpect(status().isOk());
    }
}*/