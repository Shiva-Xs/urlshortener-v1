package com.shivaxdev.urlshortener.domain.models;

public record CreateShortUrlCmd(
        String originalUrl,
        boolean isPrivate,
        Integer expirationInDays,
        Long userId
) {
}
