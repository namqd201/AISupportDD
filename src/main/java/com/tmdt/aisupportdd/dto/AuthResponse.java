package com.tmdt.aisupportdd.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {
    private String accessToken;
    private String tokenType;
    private Long expiresInMs;
    private Long userId;
    private String email;
    private String name;
    private Boolean isNewUser;
}
