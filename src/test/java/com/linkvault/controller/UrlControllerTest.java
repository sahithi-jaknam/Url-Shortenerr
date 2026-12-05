package com.linkvault.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.enums.UrlStatus;
import com.linkvault.security.JwtService;
import com.linkvault.service.UrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UrlController.class)
@AutoConfigureMockMvc(addFilters = false)
class UrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UrlService urlService;

    @MockBean
    private JwtService jwtService;

    @Test
    void createShortUrlWithValidOriginalUrlReturnsCreatedAndShortCode() throws Exception {
        when(urlService.createShortUrl(any(CreateUrlRequest.class)))
                .thenReturn(new UrlResponse(
                        1L,
                        "https://example.com",
                        "abc123",
                        "http://localhost:8080/shorturl/abc123",
                        true,
                        UrlStatus.ACTIVE,
                        0L,
                        null,
                        null,
                        null,
                        null
                ));

        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"https://example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").value("abc123"));
    }

    @Test
    void createShortUrlWithoutOriginalUrlReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createShortUrlWithEmptyOriginalUrlReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createShortUrlWithWhitespaceOriginalUrlReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createShortUrlWithInvalidUrlFormatReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":\"not a URL\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createShortUrlWithMalformedJsonReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"originalUrl\":"))
                .andExpect(status().isBadRequest());
    }
}
