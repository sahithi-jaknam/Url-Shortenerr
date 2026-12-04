package com.linkvault.controller;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.linkvault.service.UrlService;

/**
 * Opening http://localhost:8080/shorturl/{shortCode} sends the browser to the original URL.
 * 302 (temporary redirect) is used so every click reaches the server and can be counted.
 */
@RestController
public class RedirectController {

    private final UrlService urlService;

    public RedirectController(UrlService urlService) {
        this.urlService = urlService;
    }

    @GetMapping("/shorturl/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String target = urlService.resolveRedirectUrl(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(target))
                .build();
    }
}
