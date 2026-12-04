package com.linkvault.dto;

public class SignupResponse {

    private Long id;
    private String username;

    public SignupResponse(Long id, String username) {
        this.id = id;
        this.username = username;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
}