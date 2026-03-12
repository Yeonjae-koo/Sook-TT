/*package com.moviely.moviely.controller;

import com.moviely.moviely.MovielyApplication;

import com.moviely.moviely.domain.User;
import com.moviely.moviely.repository.UserRepository;
import com.moviely.moviely.service.UserService;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Disabled
@SpringBootTest(classes = MovielyApplication.class)
@AutoConfigureMockMvc(addFilters = false)
public class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    private UserCreateForm userCreateForm;
    @MockBean
    private UserService userService;

    @BeforeEach
    void setup(){
        UserCreateForm userCreateForm = new UserCreateForm();
        userCreateForm.setUser_email("test@Example.com");
        userCreateForm.setUser_pwd("test1234");
        userCreateForm.setGender("female");
        userCreateForm.setAge(25);

        User newUser = new User();
        newUser.setUserEmail(userCreateForm.getUser_email());
        newUser.setUserPwd(userCreateForm.getUser_pwd()); // 실제로는 비밀번호를 암호화해야 할 수 있음
        newUser.setGender(userCreateForm.getGender());
        newUser.setAge(userCreateForm.getAge());
        userRepository.save(newUser);


    }
    @AfterEach
    void afterEach() {
        userRepository.deleteAll();

    }

    @Test
    @DisplayName("로그인 화면 보이는지 테스트")
    public void loginForm() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    @DisplayName("로그인 처리 테스트")
    public void testUserLogin() throws Exception {
        mockMvc.perform(post("/login")
                .param("userEmail", "newuser@example.com")
                .param("userPwd", "password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

}*/