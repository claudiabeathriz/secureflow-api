package com.secureflow.secureflow_api.auth.dto;

public record RegisterRequest(
        String name,
        String email,
        String password
) {
}