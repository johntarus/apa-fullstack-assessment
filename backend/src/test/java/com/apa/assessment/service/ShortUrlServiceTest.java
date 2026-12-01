package com.apa.assessment.service;

import com.apa.assessment.dto.CreateShortUrlRequest;
import com.apa.assessment.entity.ShortUrl;
import com.apa.assessment.exception.ResourceNotFoundException;
import com.apa.assessment.repository.ShortUrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShortUrlServiceTest {

    private static final String BASE_URL = "http://localhost:8080/r";
    private static final String URL = "https://example.com/long/path";

    @Mock
    private ShortUrlRepository repository;

    private ShortUrlService service;

    @BeforeEach
    void setUp() {
        service = new ShortUrlService(repository, BASE_URL);
    }

    // Simulates what the database does on save: assign id and timestamp
    private static ShortUrl persisted(String url, String code) {
        ShortUrl entity = new ShortUrl(url, code);
        entity.setId(UUID.randomUUID());
        entity.setCreatedAt(Instant.now());
        return entity;
    }

    @Test
    void create_newUrl_savesTrimmedUrlWithGeneratedCode() {
        when(repository.findByOriginalUrl(URL)).thenReturn(Optional.empty());
        when(repository.existsByShortCode(anyString())).thenReturn(false);
        when(repository.saveAndFlush(any(ShortUrl.class)))
                .thenAnswer(inv -> {
                    ShortUrl s = inv.getArgument(0);
                    return persisted(s.getOriginalUrl(), s.getShortCode());
                });

        ShortUrlService.CreateResult result = service.create(new CreateShortUrlRequest("  " + URL + "  "));

        ArgumentCaptor<ShortUrl> saved = ArgumentCaptor.forClass(ShortUrl.class);
        verify(repository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getOriginalUrl()).isEqualTo(URL);
        assertThat(saved.getValue().getShortCode()).matches("[A-Za-z0-9]{6}");

        assertThat(result.created()).isTrue();
        assertThat(result.link().originalUrl()).isEqualTo(URL);
        assertThat(result.link().shortUrl()).isEqualTo(BASE_URL + "/" + saved.getValue().getShortCode());
    }

    @Test
    void create_existingUrl_returnsExistingLinkWithoutSaving() {
        ShortUrl existing = persisted(URL, "abc123");
        when(repository.findByOriginalUrl(URL)).thenReturn(Optional.of(existing));

        ShortUrlService.CreateResult result = service.create(new CreateShortUrlRequest(URL));

        assertThat(result.created()).isFalse();
        assertThat(result.link().shortCode()).isEqualTo("abc123");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void create_concurrentDuplicate_returnsTheLinkThatWon() {
        ShortUrl winner = persisted(URL, "win123");
        // First lookup: not there yet. Lookup after the failed insert: the other request stored it.
        when(repository.findByOriginalUrl(URL)).thenReturn(Optional.empty(), Optional.of(winner));
        when(repository.existsByShortCode(anyString())).thenReturn(false);
        when(repository.saveAndFlush(any(ShortUrl.class)))
                .thenThrow(new DataIntegrityViolationException("uk_short_urls_original_url"));

        ShortUrlService.CreateResult result = service.create(new CreateShortUrlRequest(URL));

        assertThat(result.created()).isFalse();
        assertThat(result.link().shortCode()).isEqualTo("win123");
        verify(repository, times(1)).saveAndFlush(any());
    }

    @Test
    void create_codeAlreadyTaken_retriesWithNewCode() {
        when(repository.findByOriginalUrl(URL)).thenReturn(Optional.empty());
        when(repository.existsByShortCode(anyString())).thenReturn(true, false);
        when(repository.saveAndFlush(any(ShortUrl.class)))
                .thenAnswer(inv -> {
                    ShortUrl s = inv.getArgument(0);
                    return persisted(s.getOriginalUrl(), s.getShortCode());
                });

        ShortUrlService.CreateResult result = service.create(new CreateShortUrlRequest(URL));

        assertThat(result.created()).isTrue();
        verify(repository, times(2)).existsByShortCode(anyString());
        verify(repository, times(1)).saveAndFlush(any());
    }

    @Test
    void create_noFreeCodeAfterMaxAttempts_throws() {
        when(repository.findByOriginalUrl(URL)).thenReturn(Optional.empty());
        when(repository.existsByShortCode(anyString())).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateShortUrlRequest(URL)))
                .isInstanceOf(IllegalStateException.class);
        verify(repository, times(5)).existsByShortCode(anyString());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void resolveOriginalUrl_existingCode_returnsUrl() {
        when(repository.findByShortCode("abc123")).thenReturn(Optional.of(persisted(URL, "abc123")));

        assertThat(service.resolveOriginalUrl("abc123")).isEqualTo(URL);
    }

    @Test
    void findByCode_existingCode_returnsLink() {
        when(repository.findByShortCode("abc123")).thenReturn(Optional.of(persisted(URL, "abc123")));

        var link = service.findByCode("abc123");

        assertThat(link.shortCode()).isEqualTo("abc123");
        assertThat(link.originalUrl()).isEqualTo(URL);
        assertThat(link.shortUrl()).isEqualTo(BASE_URL + "/abc123");
    }

    @Test
    void findByCode_unknownCode_throwsNotFound() {
        when(repository.findByShortCode("nope12")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByCode("nope12"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("nope12");
    }
}
