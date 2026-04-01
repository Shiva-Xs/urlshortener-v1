package com.shivaxdev.urlshortener.domain.models;

import java.time.Instant;

// Read-only view of a ShortUrl used for API responses and service return values
public record ShortUrlDto(
        Long id,
        String shortKey,
        String originalUrl,
        Boolean isPrivate,
        Instant expiresAt,
        Long clickCount,
        Instant createdAt) {
}
