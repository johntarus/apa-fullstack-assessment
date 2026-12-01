package com.apa.assessment.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

// The URL rule lives in a regex, so check it against real inputs
class CreateShortUrlRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://example.com",
            "http://example.com/path?q=1&x=y#frag",
            "HTTPS://EXAMPLE.COM",
            "  https://example.com/with-surrounding-spaces  ",
            "http://localhost:3000"
    })
    void validUrls_pass(String url) {
        assertThat(validator.validate(new CreateShortUrlRequest(url))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "   ",
            "example.com",
            "ftp://example.com",
            "javascript:alert(1)",
            "https://",
            "https://exa mple.com"
    })
    void invalidUrls_fail(String url) {
        assertThat(validator.validate(new CreateShortUrlRequest(url))).isNotEmpty();
    }

    @Test
    void tooLongUrl_fails() {
        String url = "https://example.com/" + "a".repeat(2048);
        assertThat(validator.validate(new CreateShortUrlRequest(url))).isNotEmpty();
    }
}
