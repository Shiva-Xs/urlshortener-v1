package com.shivaxdev.urlshortener.domain.services;

import com.shivaxdev.urlshortener.ApplicationProperties;
import com.shivaxdev.urlshortener.domain.entities.ShortUrl;
import com.shivaxdev.urlshortener.domain.models.*;
import com.shivaxdev.urlshortener.domain.repositories.ShortUrlRepository;
import com.shivaxdev.urlshortener.domain.repositories.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.shivaxdev.urlshortener.domain.services.RandomUtils.generateRandomShortKey;
import static java.time.temporal.ChronoUnit.DAYS;

@Service
@Transactional(readOnly = true)
public class ShortUrlService {

    private final ShortUrlRepository shortUrlRepository;
    private final ApplicationProperties properties;
    private final UserRepository userRepository;

    public ShortUrlService(ShortUrlRepository shortUrlRepository,
                           ApplicationProperties properties,
                           UserRepository userRepository) {
        this.shortUrlRepository = shortUrlRepository;
        this.properties = properties;
        this.userRepository = userRepository;
    }

    public PagedResult<ShortUrlDto> getUserShortUrls(Long userId, int page, int pageSize) {
        Pageable pageable = pageRequest(page, pageSize);
        return PagedResult.from(shortUrlRepository.findByCreatedById(userId, pageable).map(this::toDto));
    }

    @Transactional
    public int deleteUserShortUrls(List<Long> ids, Long userId) {
        if (ids != null && !ids.isEmpty() && userId != null) {
            return shortUrlRepository.deleteByIdInAndCreatedById(ids, userId);
        }
        return 0;
    }

    @Transactional
    public ShortUrlDto createShortUrl(CreateShortUrlCmd cmd) {
        if (cmd.originalUrl().startsWith(properties.baseUrl() + "/s/")) {
            throw new RuntimeException("Cannot shorten an already-shortened URL.");
        }
        var shortUrl = new ShortUrl();
        shortUrl.setOriginalUrl(cmd.originalUrl());
        shortUrl.setShortKey(uniqueShortKey());

        if (cmd.userId() == null) {
            shortUrl.setIsPrivate(false);
            shortUrl.setExpiresAt(Instant.now().plus(properties.defaultExpiryInDays(), DAYS));
        } else {
            shortUrl.setCreatedBy(userRepository.findById(cmd.userId())
                    .orElseThrow(() -> new RuntimeException("User not found: " + cmd.userId())));
            shortUrl.setIsPrivate(cmd.isPrivate());
            shortUrl.setExpiresAt(cmd.expirationInDays() != null
                    ? Instant.now().plus(cmd.expirationInDays(), DAYS) : null);
        }
        shortUrl.setClickCount(0L);
        shortUrl.setCreatedAt(Instant.now());
        shortUrlRepository.save(shortUrl);
        return toDto(shortUrl);
    }

    private String uniqueShortKey() {
        for (int i = 0; i < 3; i++) {
            String key = generateRandomShortKey();
            if (!shortUrlRepository.existsByShortKey(key)) return key;
        }
        throw new RuntimeException("Failed to generate a unique short key; please try again.");
    }

    @Transactional
    public AccessResult accessShortUrl(String shortKey, Long userId) {
        Optional<ShortUrl> opt = shortUrlRepository.findByShortKey(shortKey);
        if (opt.isEmpty()) return AccessResult.notFound();

        ShortUrl shortUrl = opt.get();
        if (shortUrl.getExpiresAt() != null && shortUrl.getExpiresAt().isBefore(Instant.now())) {
            return AccessResult.expired();
        }
        if (Boolean.TRUE.equals(shortUrl.getIsPrivate())
                && shortUrl.getCreatedBy() != null
                && !Objects.equals(shortUrl.getCreatedBy().getId(), userId)) {
            return AccessResult.privateDenied();
        }

        shortUrlRepository.incrementClickCount(shortUrl.getId());
        return AccessResult.success(toDto(shortUrl));
    }

    private ShortUrlDto toDto(ShortUrl su) {
        return new ShortUrlDto(su.getId(), su.getShortKey(), su.getOriginalUrl(),
                su.getIsPrivate(), su.getExpiresAt(), su.getClickCount(), su.getCreatedAt());
    }

    private Pageable pageRequest(int page, int size) {
        return PageRequest.of(Math.max(page - 1, 0), size, Sort.Direction.DESC, "createdAt");
    }
}
