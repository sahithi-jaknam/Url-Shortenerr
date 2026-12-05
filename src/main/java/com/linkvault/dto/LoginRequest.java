package com.linkvault.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @Schema(description = "Registered username", example = "vishnu")
    @NotBlank(message = "Username is required")
    private String username;

    @Schema(description = "Account password", example = "Test@1234")
    @NotBlank(message = "Password is required")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}