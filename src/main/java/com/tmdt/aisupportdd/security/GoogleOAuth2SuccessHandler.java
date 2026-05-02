package com.tmdt.aisupportdd.security;

import com.tmdt.aisupportdd.dto.AuthResponse;
import com.tmdt.aisupportdd.service.GoogleAuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class GoogleOAuth2SuccessHandler implements AuthenticationSuccessHandler {
    private final GoogleAuthService googleAuthService;

    @Value("${app.oauth2.redirect-uri}")
    private String oauth2RedirectUri;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        try {
            OAuth2User principal = (OAuth2User) authentication.getPrincipal();
            String email = principal.getAttribute("email");
            String name = principal.getAttribute("name");

            if (email == null || email.isBlank()) {
                throw new ResponseStatusException(
                        org.springframework.http.HttpStatus.UNAUTHORIZED,
                        "Google account does not provide email"
                );
            }

            AuthResponse authResponse = googleAuthService.loginWithGoogleProfile(email, name);
            String redirect = oauth2RedirectUri
                    + "?token=" + URLEncoder.encode(authResponse.getAccessToken(), StandardCharsets.UTF_8)
                    + "&userId=" + authResponse.getUserId();
            response.sendRedirect(redirect);
        } catch (Exception ex) {
            response.sendRedirect("/login?error");
        }
    }
}
