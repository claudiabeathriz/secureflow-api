package com.secureflow.secureflow_api.auth.dto;

public record LoginRequest(
    String email,
    String password
) {
}
