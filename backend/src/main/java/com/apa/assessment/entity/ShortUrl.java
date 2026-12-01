package com.apa.assessment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

// A long URL and the short code that redirects to it.
// Uniqueness is enforced in the database, not only in the service:
// - shortCode: two links can never share a code
// - originalUrl: the same long URL is only stored once (we return the existing link)
@Entity
@Table(name = "short_urls", uniqueConstraints = {
        @UniqueConstraint(name = "uk_short_urls_short_code", columnNames = "short_code"),
        @UniqueConstraint(name = "uk_short_urls_original_url", columnNames = "original_url")
})
@Getter
@Setter
@NoArgsConstructor
public class ShortUrl {

    public static final int MAX_URL_LENGTH = 2048;
    public static final int CODE_LENGTH = 6;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "original_url", nullable = false, length = MAX_URL_LENGTH)
    private String originalUrl;

    @Column(name = "short_code", nullable = false, length = CODE_LENGTH)
    private String shortCode;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public ShortUrl(String originalUrl, String shortCode) {
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
