package com.apa.assessment.repository;

import com.apa.assessment.entity.ShortUrl;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, UUID> {

    // Idempotent create: return the existing link for a URL instead of storing a duplicate
    Optional<ShortUrl> findByOriginalUrl(String originalUrl);

    // Redirect and lookup by code
    Optional<ShortUrl> findByShortCode(String shortCode);

    // Cheap pre-check when generating a code; the unique constraint is the real guarantee
    boolean existsByShortCode(String shortCode);

    // Frontend list, newest first
    List<ShortUrl> findAllByOrderByCreatedAtDesc();
}
