package com.apa.assessment.controller;

import com.apa.assessment.dto.CreateShortUrlRequest;
import com.apa.assessment.dto.ShortUrlResponse;
import com.apa.assessment.service.ShortUrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Short URLs", description = "Create and look up short links")
@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
public class ShortUrlController {

    private final ShortUrlService service;

    @Operation(summary = "Shorten a URL (201 if new, 200 if the URL was already shortened)")
    @PostMapping
    public ResponseEntity<ShortUrlResponse> create(@Valid @RequestBody CreateShortUrlRequest request) {
        ShortUrlService.CreateResult result = service.create(request);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.link());
    }

    @Operation(summary = "List all short links, newest first")
    @GetMapping
    public List<ShortUrlResponse> findAll() {
        return service.findAll();
    }

    @Operation(summary = "Get a short link by its code")
    @GetMapping("/{code}")
    public ShortUrlResponse findByCode(@PathVariable String code) {
        return service.findByCode(code);
    }
}
