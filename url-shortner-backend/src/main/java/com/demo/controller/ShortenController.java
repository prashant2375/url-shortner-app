package com.demo.controller;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.demo.dto.ShortenRequest;
import com.demo.dto.ShortenResponse;
import com.demo.service.UrlService;

@RestController
@RequestMapping("/api")
public class ShortenController {

    private final UrlService urlService;

    public ShortenController(UrlService urlService) {
        this.urlService = urlService;
    }

    // 🔹 Create short URL (supports custom alias)
    @PostMapping("/shorten")
    public ResponseEntity<?> shorten(@RequestBody @Valid ShortenRequest request) {
        try {
            ShortenResponse response = urlService.shorten(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            // If alias already exists or invalid
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creating short URL");
        }
    }

    // 🔹 Find by ID
    @GetMapping("/findOne/{id}")
    public ShortenResponse get(@PathVariable long id) {
        return urlService.findById(id);
    }

    // 🔹 Find by short code
    @GetMapping("/findByCode/{code}")
    public ShortenResponse get(@PathVariable String code) {
        return urlService.findByCode(code);
    }

    // 🔹 Get URLs created by logged-in user
    @GetMapping("/my-urls")
    public List<ShortenResponse> getMyUrls() {
        return urlService.getUrlsForCurrentUser();
    }

    // 🔹 Redirect endpoint (browser clicks)
    @GetMapping("/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        try {
            ShortenResponse response = urlService.findByCode(code);
            if (response == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found");
            }
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header("Location", response.getOriginalUrl())
                    .build();
        } catch (ResponseStatusException e) {
            throw e; // let it pass through for Spring to handle
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error while redirecting");
        }
    }
}
