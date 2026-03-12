package com.moviely.moviely.controller;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.moviely.moviely.domain.User;
import com.moviely.moviely.repository.UserRepository;
import com.moviely.moviely.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@Controller
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private static final Logger logger = Logger.getLogger(UserController.class.getName());

    @PostMapping("/login")
    public ResponseEntity<?> loginWithGoogle(@RequestBody Map<String, String> body) {
        String tokenId = body.get("token");

        logger.info("Received tokenId: " + tokenId);

        if (tokenId == null || tokenId.isEmpty()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Token ID is missing");
            return ResponseEntity.status(400).body(errorResponse);
        }

        OidcUser oidcUser = verifyTokenId(tokenId);
        if (oidcUser == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid ID token");
            return ResponseEntity.status(401).body(errorResponse);
        }
        String email = oidcUser.getEmail();

        User user = userRepository.findByEmail(email);
        boolean isNewUser = false;
        if (user == null) {
            user = new User();
            user.setEmail(email);
            user.setName(oidcUser.getFullName());
            user.setPicture((String) oidcUser.getAttributes().get("picture"));
            user.setGender((String) oidcUser.getAttributes().get("gender"));
            user.setAge((Integer) oidcUser.getAttributes().getOrDefault("age", null));
            userRepository.save(user);
            isNewUser = true;
        }

        String jwtToken = jwtUtil.generateToken(user.getEmail());
        Map<String, Object> response = new HashMap<>();
        response.put("jwtToken", jwtToken);
        response.put("user", user);
        response.put("isNewUser", isNewUser);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/login")
    public String login() {
        return "redirect:/oauth2/authorization/google";
    }

    @GetMapping("/login/success")
    public ResponseEntity<?> loginSuccess() {
        return ResponseEntity.ok("Login Successful!");
    }

    @PostMapping("/update-info")
    public ResponseEntity<?> updateUserInfo(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String gender = body.get("gender");
        Integer age = Integer.parseInt(body.get("age"));

        User user = userRepository.findByEmail(email);
        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        user.setGender(gender);
        user.setAge(age);
        userRepository.save(user);

        return ResponseEntity.ok("User info updated successfully");
    }

    private OidcUser verifyTokenId(String tokenId) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(GoogleNetHttpTransport.newTrustedTransport(), JacksonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList("13094654813-nqglekemv1iff66rsq4luqftbfgv51hi.apps.googleusercontent.com"))
                    .build();

            GoogleIdToken idToken = verifier.verify(tokenId);
            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();

                Map<String, Object> claims = payload;
                Instant issuedAt = Instant.ofEpochSecond(payload.getIssuedAtTimeSeconds());
                Instant expiration = Instant.ofEpochSecond(payload.getExpirationTimeSeconds());
                OidcIdToken oidcIdToken = new OidcIdToken(tokenId, issuedAt, expiration, claims);

                return new DefaultOidcUser(Collections.emptyList(), oidcIdToken);
            } else {
                return null;
            }
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}