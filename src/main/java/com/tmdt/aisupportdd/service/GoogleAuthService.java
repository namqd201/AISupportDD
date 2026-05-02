package com.tmdt.aisupportdd.service;

import com.tmdt.aisupportdd.dto.AuthResponse;
import com.tmdt.aisupportdd.entity.User;
import com.tmdt.aisupportdd.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class GoogleAuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final WebClient.Builder webClientBuilder;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;

    @Transactional
    public AuthResponse loginWithGoogle(String idToken) {
        Map<String, Object> tokenInfo = verifyGoogleToken(idToken);
        String email = getString(tokenInfo, "email");
        String name = getString(tokenInfo, "name");
        String audience = getString(tokenInfo, "aud");
        String emailVerified = getString(tokenInfo, "email_verified");

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google token does not contain email");
        }
        if (!"true".equalsIgnoreCase(emailVerified)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google email is not verified");
        }
        if (googleClientId == null || googleClientId.isBlank() || googleClientId.startsWith("your-")) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "spring.security.oauth2.client.registration.google.client-id is not configured"
            );
        }
        if (!googleClientId.equals(audience)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google token audience mismatch");
        }

        return loginWithGoogleProfile(email, name);
    }

    @Transactional
    public AuthResponse loginWithGoogleProfile(String email, String name) {
        String normalizedEmail = email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail).orElse(null);
        boolean isNewUser = false;

        if (user == null) {
            user = new User();
            user.setEmail(normalizedEmail);
            user.setName((name == null || name.isBlank()) ? normalizedEmail : name.trim());
            isNewUser = true;
        } else if (name != null && !name.isBlank() && !name.equals(user.getName())) {
            user.setName(name.trim());
        }

        User savedUser = userRepository.save(user);
        String accessToken = jwtService.generateToken(savedUser.getId(), savedUser.getEmail(), savedUser.getName());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresInMs(jwtService.getExpirationMs())
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .name(savedUser.getName())
                .isNewUser(isNewUser)
                .build();
    }

    private Map<String, Object> verifyGoogleToken(String idToken) {
        try {
            return webClientBuilder.baseUrl("https://oauth2.googleapis.com")
                    .build()
                    .get()
                    .uri(uriBuilder -> uriBuilder.path("/tokeninfo").queryParam("id_token", idToken).build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                    })
                    .block();
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google idToken");
        }
    }

    private String getString(Map<String, Object> payload, String key) {
        if (payload == null || payload.get(key) == null) {
            return null;
        }
        return String.valueOf(payload.get(key));
    }
}
