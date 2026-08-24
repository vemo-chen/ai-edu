package com.aiedu.auth;

public record LoginResponse(
        Long userId,
        String role,
        String name,
        String token
) {
}
