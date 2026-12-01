package com.apa.assessment.service;

import com.apa.assessment.dto.CreateShortUrlRequest;
import com.apa.assessment.dto.ShortUrlResponse;
import com.apa.assessment.entity.ShortUrl;
import com.apa.assessment.exception.ResourceNotFoundException;
import com.apa.assessment.repository.ShortUrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShortUrlService {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ShortUrlRepository repository;

    @Value("${app.short-url.base-url}")
    private final String baseUrl;

    // Returned to the controller so it can answer 201 (new link) or 200 (existing link)
    public record CreateResult(ShortUrlResponse link, boolean created) {
    }

    // Deliberately NOT @Transactional: each repository call runs in its own short transaction.
    // If saveAndFlush hits a unique constraint, only that insert is rolled back and we can
    // still read the winning row afterwards.
    public CreateResult create(CreateShortUrlRequest request) {
        String url = request.originalUrl().trim();

        // Idempotency: the same URL always maps to the same short link
        var existing = repository.findByOriginalUrl(url);
        if (existing.isPresent()) {
            return new CreateResult(toResponse(existing.get()), false);
        }

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String code = generateCode();
            if (repository.existsByShortCode(code)) {
                continue; // code already taken, try another
            }
            try {
                ShortUrl saved = repository.saveAndFlush(new ShortUrl(url, code));
                return new CreateResult(toResponse(saved), true);
            } catch (DataIntegrityViolationException ex) {
                // Either a concurrent request stored the same URL (return it),
                // or another request grabbed this code in the meantime (retry)
                var winner = repository.findByOriginalUrl(url);
                if (winner.isPresent()) {
                    return new CreateResult(toResponse(winner.get()), false);
                }
                log.debug("Short code collision on attempt {}, retrying", attempt);
            }
        }
        throw new IllegalStateException("Could not generate a unique short code");
    }

    @Transactional(readOnly = true)
    public List<ShortUrlResponse> findAll() {
        return repository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShortUrlResponse findByCode(String code) {
        return toResponse(getByCode(code));
    }

    // Used by the redirect endpoint
    @Transactional(readOnly = true)
    public String resolveOriginalUrl(String code) {
        return getByCode(code).getOriginalUrl();
    }

    private ShortUrl getByCode(String code) {
        return repository.findByShortCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Short link '" + code + "' not found"));
    }

    private String generateCode() {
        StringBuilder sb = new StringBuilder(ShortUrl.CODE_LENGTH);
        for (int i = 0; i < ShortUrl.CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    private ShortUrlResponse toResponse(ShortUrl entity) {
        return ShortUrlResponse.from(entity, baseUrl);
    }
}
