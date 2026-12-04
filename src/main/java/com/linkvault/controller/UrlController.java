package com.linkvault.controller;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UpdateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.service.UrlService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/urls")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping
    public ResponseEntity<UrlResponse> createShortUrl(@Valid @RequestBody CreateUrlRequest request) {
        UrlResponse created = urlService.createShortUrl(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<Page<UrlResponse>> listUrls(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        return ResponseEntity.ok(urlService.listUrls(search, page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UrlResponse> getUrlById(@PathVariable Long id) {
        return ResponseEntity.ok(urlService.getUrlById(id));
    }

    @GetMapping("/code/{shortCode}")
    public ResponseEntity<UrlResponse> getUrlByShortCode(@PathVariable String shortCode) {
        return ResponseEntity.ok(urlService.getUrlByShortCode(shortCode));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UrlResponse> updateUrl(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUrlRequest request
    ) {
        return ResponseEntity.ok(urlService.updateUrl(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UrlResponse> patchUrl(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUrlRequest request
    ) {
        return ResponseEntity.ok(urlService.updateUrl(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUrl(@PathVariable Long id) {
        urlService.deleteUrl(id);
        return ResponseEntity.noContent().build();
    }
}
