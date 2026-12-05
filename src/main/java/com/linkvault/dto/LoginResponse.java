package com.linkvault.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class LoginResponse {

    @Schema(description = "User id", example = "1")
    private Long id;

    @Schema(description = "Username", example = "vishnu")
    private String username;

    @Schema(description = "Result message", example = "Login successful")
    private String message;

    @Schema(description = "JWT token to send as Authorization: Bearer <token>", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    public LoginResponse(Long id, String username, String message, String token) {
        this.id = id;
        this.username = username;
        this.message = message;
        this.token = token;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getMessage() { return message; }
    public String getToken() { return token; }
}