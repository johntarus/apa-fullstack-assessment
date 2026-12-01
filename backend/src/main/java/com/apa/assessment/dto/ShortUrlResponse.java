package com.apa.assessment.dto;

import com.apa.assessment.entity.ShortUrl;

import java.time.Instant;
import java.util.UUID;

// What the API returns for a link; shortUrl is the full clickable redirect URL
public record ShortUrlResponse(
        UUID id,
        String originalUrl,
        String shortCode,
        String shortUrl,
        Instant createdAt
) {
    // baseUrl comes from configuration (app.short-url.base-url), e.g. http://localhost:8080/r
    public static ShortUrlResponse from(ShortUrl entity, String baseUrl) {
        return new ShortUrlResponse(
                entity.getId(),
                entity.getOriginalUrl(),
                entity.getShortCode(),
                baseUrl + "/" + entity.getShortCode(),
                entity.getCreatedAt()
        );
    }
}
