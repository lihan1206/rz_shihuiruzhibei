package com.shihui.rz.dto;

public record LoginView(
        String token,
        String username,
        String role,
        String displayName
) {
}

