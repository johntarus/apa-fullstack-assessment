package com.apa.assessment.dto;

import com.apa.assessment.entity.ShortUrl;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Body of POST /api/urls
public record CreateShortUrlRequest(
        @NotBlank(message = "URL is required")
        @Size(max = ShortUrl.MAX_URL_LENGTH, message = "URL must be at most 2048 characters")
        // http or https, a host, no inner whitespace; surrounding spaces allowed (the service trims them)
        @Pattern(regexp = "(?i)^\\s*https?://[^\\s/?#]+[^\\s]*\\s*$",
                message = "URL must start with http:// or https:// and contain no spaces")
        String originalUrl
) {
}
