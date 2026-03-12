package com.moviely.moviely.service;

import com.moviely.moviely.domain.User;
import com.moviely.moviely.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CustomOidcUserService extends OidcUserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) {
        OidcUser oidcUser = super.loadUser(userRequest);
        Map<String, Object> attributes = oidcUser.getAttributes();

        String email = (String) attributes.get("email");
        User user = userRepository.findByEmail(email);

        if (user == null) {
            user = new User();
            user.setEmail(email);
            user.setName((String) attributes.get("name"));
            user.setGender((String) attributes.get("gender"));

            if (attributes.containsKey("age")) {
                user.setAge((Integer) attributes.get("age"));
            } else {
                user.setAge(null);
            }

            userRepository.save(user);
        }

        return oidcUser;
    }
}