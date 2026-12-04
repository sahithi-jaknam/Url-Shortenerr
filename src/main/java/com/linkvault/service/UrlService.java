package com.linkvault.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linkvault.dto.CreateUrlRequest;
import com.linkvault.dto.UpdateUrlRequest;
import com.linkvault.dto.UrlResponse;
import com.linkvault.entity.Url;
import com.linkvault.enums.UrlStatus;
import com.linkvault.exception.InvalidShortCodeException;
import com.linkvault.exception.ResourceNotFoundException;
import com.linkvault.exception.UrlDisabledException;
import com.linkvault.exception.UrlExpiredException;
import com.linkvault.repository.UrlRepository;
import com.linkvault.util.Base62;

@Service
public class UrlService {

    // A Base62 code of a Long id is at most 11 characters long.
    private static final Pattern SHORT_CODE_PATTERN = Pattern.compile("^[a-zA-Z0-9]{1,11}$");
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "originalUrl", "shortCode", "active", "clickCount",
            "createdAt", "updatedAt", "expiresAt", "lastAccessedAt"
    );

    private final UrlRepository urlRepository;
    private final Clock clock;
    private final String baseUrl;

    public UrlService(
            UrlRepository urlRepository,
            Clock clock,
            @Value("${app.base-url:http://localhost:8080/shorturl}") String baseUrl
    ) {
        this.urlRepository = urlRepository;
        this.clock = clock;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    /**
     * CREATE:  original url -> row with auto id -> Base62(id) -> short code -> shorturl/{code}
     * Everything runs in ONE transaction: if a step fails, nothing is saved.
     */
    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request) {
        // Step 1: save the row. The database gives it the next id (1, 2, 3, 4 ...).
        Url url = new Url(request.getOriginalUrl().trim(), request.getExpireAt());
        Url saved = urlRepository.save(url);

        // Step 2: turn that id into a unique code (e.g. 125 -> "CB").
        String shortCode = Base62.encode(saved.getId());

        // Step 3: store the code on the same row.
        saved.setShortCode(shortCode);
        saved = urlRepository.save(saved);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public UrlResponse getUrlById(Long id) {
        Url url = findByIdOrThrow(id);
        return toResponse(url);
    }

    @Transactional(readOnly = true)
    public UrlResponse getUrlByShortCode(String shortCode) {
        return toResponse(findByShortCodeOrThrow(shortCode));
    }

    @Transactional(readOnly = true)
    public Page<UrlResponse> listUrls(String search, int page, int size, String sortBy, String sortDir) {
        String resolvedSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "createdAt";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(direction, resolvedSortBy));

        Page<Url> results = (search != null && !search.isBlank())
                ? urlRepository.findByOriginalUrlContainingIgnoreCase(search.trim(), pageable)
                : urlRepository.findAll(pageable);

        return results.map(this::toResponse);
    }

    @Transactional
    public UrlResponse updateUrl(Long id, UpdateUrlRequest request) {
        Url url = findByIdOrThrow(id);
        if (request.getOriginalUrl() != null && !request.getOriginalUrl().isBlank()) {
            url.setOriginalUrl(request.getOriginalUrl().trim());
        }
        if (request.getActive() != null) {
            url.setActive(request.getActive());
        }
        if (request.getExpiresAt() != null) {
            url.setExpiresAt(request.getExpiresAt());
        }
        Url saved = urlRepository.save(url);
        return toResponse(saved);
    }

    @Transactional
    public void deleteUrl(Long id) {
        Url url = findByIdOrThrow(id);
        urlRepository.delete(url);
    }

    /**
     * OPEN THE LINK:  code -> Base62 decode -> id -> row -> original url
     */
    @Transactional
    public String resolveRedirectUrl(String shortCode) {
        Url url = findByShortCodeOrThrow(shortCode);

        if (!Boolean.TRUE.equals(url.getActive())) {
            throw new UrlDisabledException("Short URL is disabled: " + shortCode);
        }
        LocalDateTime now = LocalDateTime.now(clock);
        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(now)) {
            throw new UrlExpiredException("Short URL has expired: " + shortCode);
        }

        url.recordClick(now);
        urlRepository.save(url);
        return url.getOriginalUrl();
    }

    private Url findByIdOrThrow(Long id) {
        return urlRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("URL not found with id: " + id));
    }

    /** Decode the code to an id, load that row, and make sure the code really belongs to it. */
    private Url findByShortCodeOrThrow(String shortCode) {
        validateShortCode(shortCode);

        long id;
        try {
            id = Base62.decode(shortCode);
        } catch (IllegalArgumentException | ArithmeticException e) {
            throw new InvalidShortCodeException("Invalid short code format: " + shortCode);
        }

        // The equals check stops fake codes like "AB" (which also decodes to id 1) from working.
        return urlRepository.findById(id)
                .filter(url -> shortCode.equals(url.getShortCode()))
                .orElseThrow(() -> new ResourceNotFoundException("URL not found for short code: " + shortCode));
    }

    private void validateShortCode(String shortCode) {
        if (shortCode == null || !SHORT_CODE_PATTERN.matcher(shortCode).matches()) {
            throw new InvalidShortCodeException("Invalid short code format: " + shortCode);
        }
    }

    private UrlResponse toResponse(Url url) {
        return new UrlResponse(
                url.getId(),
                url.getOriginalUrl(),
                url.getShortCode(),
                baseUrl + "/" + url.getShortCode(),
                url.getActive(),
                resolveStatus(url),
                url.getClickCount(),
                url.getCreatedAt(),
                url.getUpdatedAt(),
                url.getExpiresAt(),
                url.getLastAccessedAt()
        );
    }

    private UrlStatus resolveStatus(Url url) {
        if (!Boolean.TRUE.equals(url.getActive())) {
            return UrlStatus.DISABLED;
        }
        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now(clock))) {
            return UrlStatus.EXPIRED;
        }
        return UrlStatus.ACTIVE;
    }
}
