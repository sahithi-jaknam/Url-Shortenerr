package com.linkvault.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class SignupResponse {

    @Schema(description = "Id of the new user", example = "1")
    private Long id;

    @Schema(description = "Username of the new user", example = "vishnu")
    private String username;

    public SignupResponse(Long id, String username) {
        this.id = id;
        this.username = username;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
}