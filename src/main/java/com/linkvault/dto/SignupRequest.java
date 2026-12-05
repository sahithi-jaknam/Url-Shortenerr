package com.linkvault.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SignupRequest {

    @Schema(description = "Unique username, 3 to 20 characters", example = "vishnu")
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be 3 to 20 characters")
    private String username;

    @Schema(description = "Password, at least 8 characters", example = "Test@1234")
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}