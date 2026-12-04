package com.linkvault.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateUrlRequest {

    @NotBlank(message = "originalUrl is required")
    @Size(max = 2048, message = "originalUrl must be at most 2048 characters")
    @Pattern(regexp = "^https?://.+", message = "originalUrl must start with http:// or https://")
    private String originalUrl;

    @JsonAlias("expiresAt")
    private LocalDateTime expireAt;

    public CreateUrlRequest(){

    }

    public CreateUrlRequest(String originalUrl, LocalDateTime expireAt){

        this.originalUrl = originalUrl;
        this.expireAt = expireAt;
    }

    public String getOriginalUrl(){
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl){
        this.originalUrl = originalUrl;
    }

    public LocalDateTime getExpireAt(){
        return expireAt;
    }

    public void setExpireAt(LocalDateTime expireAt){
        this.expireAt = expireAt;
    }
}
