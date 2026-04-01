package com.shivaxdev.urlshortener.web.controllers;

import com.shivaxdev.urlshortener.ApplicationProperties;
import com.shivaxdev.urlshortener.domain.models.CreateShortUrlCmd;
import com.shivaxdev.urlshortener.domain.models.PagedResult;
import com.shivaxdev.urlshortener.domain.models.ShortUrlDto;
import com.shivaxdev.urlshortener.domain.services.ShortUrlService;
import com.shivaxdev.urlshortener.web.util.SecurityUtils;
import com.shivaxdev.urlshortener.web.util.ValidationUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/urls")
public class ShortUrlRestController {

    private final ShortUrlService shortUrlService;
    private final ApplicationProperties properties;
    private final SecurityUtils securityUtils;

    public ShortUrlRestController(ShortUrlService shortUrlService,
                                  ApplicationProperties properties,
                                  SecurityUtils securityUtils) {
        this.shortUrlService = shortUrlService;
        this.properties = properties;
        this.securityUtils = securityUtils;
    }

    // Public: any visitor (guest or logged-in) can create a short URL.
    // @URL catches format garbage (no scheme, wrong scheme, malformed) before we hit the service.
    @PostMapping
    public ResponseEntity<?> createShortUrl(
            @Valid @RequestBody CreateUrlRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(Map.of("errors", ValidationUtils.validationErrors(bindingResult)));
        }

        try {
            Long userId = securityUtils.getCurrentUserId();
            boolean isPrivate = userId != null && Boolean.TRUE.equals(request.isPrivate());
            var cmd = new CreateShortUrlCmd(request.originalUrl(), isPrivate, request.expirationInDays(), userId);
            ShortUrlDto created = shortUrlService.createShortUrl(cmd);
            String fullShortUrl = properties.baseUrl() + "/s/" + created.shortKey();
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    new CreateUrlResponse(
                            created.id(),
                            created.shortKey(),
                            fullShortUrl,
                            created.originalUrl(),
                            created.isPrivate(),
                            created.expiresAt(),
                            created.clickCount(),
                            created.createdAt()
                    )
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Bad Request", "message", e.getMessage()));
        }
    }

    // Protected: paginated list of the current user's short URLs
    @GetMapping("/my")
    public PagedResult<ShortUrlDto> listMyUrls(@RequestParam(defaultValue = "1") int page) {
        Long currentUserId = securityUtils.getCurrentUserId();
        return shortUrlService.getUserShortUrls(currentUserId, page, properties.pageSize());
    }

    // Protected: delete URLs by ID — only deletes URLs owned by the current user
    @PostMapping("/delete")
    public ResponseEntity<?> deleteUrls(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Bad Request", "message", "No IDs provided"));
        }
        Long currentUserId = securityUtils.getCurrentUserId();
        int deleted = shortUrlService.deleteUserShortUrls(ids, currentUserId);
        return ResponseEntity.ok(Map.of("success", true, "deleted", deleted));
    }

    // Request body for URL creation
    public record CreateUrlRequest(
            @NotBlank(message = "Original URL is required")
            @URL(message = "Must be a valid URL (e.g. https://example.com)")
            String originalUrl,

            Boolean isPrivate,

            @Min(value = 1, message = "Expiration must be at least 1 day")
            @Max(value = 365, message = "Expiration cannot exceed 365 days")
            Integer expirationInDays
    ) {}

    // Response body for URL creation — typed record instead of raw HashMap
    public record CreateUrlResponse(
            Long id,
            String shortKey,
            String shortUrl,
            String originalUrl,
            Boolean isPrivate,
            Instant expiresAt,
            Long clickCount,
            Instant createdAt
    ) {}
}
