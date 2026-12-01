package com.apa.assessment.controller;

import com.apa.assessment.service.ShortUrlService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

// The public short link: GET /r/{code} -> 302 to the original URL.
// Kept outside /api so the link is short and works from any browser.
@RestController
@RequiredArgsConstructor
public class RedirectController {

    private final ShortUrlService service;

    @GetMapping("/r/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String target = service.resolveOriginalUrl(code);
        return ResponseEntity.status(HttpStatus.FOUND).header(HttpHeaders.LOCATION, target).build();
    }
}
