package com.tmdt.aisupportdd.controller;

import com.tmdt.aisupportdd.dto.AuthResponse;
import com.tmdt.aisupportdd.dto.GoogleLoginRequest;
import com.tmdt.aisupportdd.service.GoogleAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication APIs")
public class AuthController {
    private final GoogleAuthService googleAuthService;

    @Value("${server.port:8080}")
    private String serverPort;

    @PostMapping("/google")
    @Operation(summary = "Login with Google idToken")
    public AuthResponse loginWithGoogle(@Valid @RequestBody GoogleLoginRequest request) {
        return googleAuthService.loginWithGoogle(request.getIdToken());
    }

    @GetMapping("/google/redirect-url")
    @Operation(summary = "Get Google OAuth redirect URL")
    public Map<String, String> getGoogleRedirectUrl() {
        return Map.of("url", "http://localhost:" + serverPort + "/oauth2/authorization/google");
    }
}
