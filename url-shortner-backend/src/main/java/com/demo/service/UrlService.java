// import org.springframework.http.ResponseEntity;
// import org.springframework.transaction.annotation.Transactional;

// import java.net.URI;
// import java.net.URISyntaxException;
// import java.util.Random;
// import java.util.UUID;


package com.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

import com.demo.dto.ShortenRequest;
import com.demo.dto.ShortenResponse;
import com.demo.entity.UrlMapping;
import com.demo.entity.User;
import com.demo.exception.NotFoundException;
import com.demo.repository.UrlMappingRepository;
import com.demo.repository.UserRepository;
import com.demo.util.Base62;

@Service
public class UrlService {

    private static final String BASE_URL = "http://localhost:8080/"; // concrete for local use

    @Autowired
    private UrlMappingRepository repository;

    @Autowired
    private UserRepository userRepository;

    // 🔹 Create short URL (with optional custom alias)
    public ShortenResponse shorten(ShortenRequest req) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);

        String codeToUse;

        // If user provided a custom alias, validate it
        if (req.getCustomAlias() != null && !req.getCustomAlias().trim().isEmpty()) {
            String alias = req.getCustomAlias().trim();

            if (repository.existsByCustomAlias(alias) || repository.existsByShortCode(alias)) {
                throw new IllegalArgumentException("Custom alias already taken. Please choose another one.");
            }

            codeToUse = alias; // use custom alias as short code
        } else {
            codeToUse = Base62.randomCode(5); // generate random code
        }

        // Create entity and save
        UrlMapping urlEntity = new UrlMapping(codeToUse, req.getOriginalUrl());
        urlEntity.setUser(user);

        // Save alias separately (so we track it distinctly)
        if (req.getCustomAlias() != null && !req.getCustomAlias().trim().isEmpty()) {
            urlEntity.setCustomAlias(req.getCustomAlias().trim());
        }

        UrlMapping saved = repository.save(urlEntity);

        String shortUrl = BASE_URL + codeToUse;
        return new ShortenResponse(codeToUse, shortUrl, req.getOriginalUrl());
    }

    // 🔹 Public shorten method without login (for testing)
    public ShortenResponse shorten2(ShortenRequest req) {
        String codeToUse;

        if (req.getCustomAlias() != null && !req.getCustomAlias().trim().isEmpty()) {
            String alias = req.getCustomAlias().trim();

            if (repository.existsByCustomAlias(alias) || repository.existsByShortCode(alias)) {
                throw new IllegalArgumentException("Custom alias already taken. Please choose another one.");
            }

            codeToUse = alias;
        } else {
            codeToUse = Base62.randomCode(5);
        }

        UrlMapping urlEntity = new UrlMapping(codeToUse, req.getOriginalUrl());

        if (req.getCustomAlias() != null && !req.getCustomAlias().trim().isEmpty()) {
            urlEntity.setCustomAlias(req.getCustomAlias().trim());
        }

        UrlMapping saved = repository.save(urlEntity);

        String shortUrl = BASE_URL + codeToUse;
        return new ShortenResponse(codeToUse, shortUrl, req.getOriginalUrl());
    }

    // 🔹 Find URL by ID
    public ShortenResponse findById(long id) {
        UrlMapping urlMapping = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Short URL not found"));
        String code = urlMapping.getShortCode();
        return new ShortenResponse(code, BASE_URL + code, urlMapping.getOriginalUrl());
    }

    // 🔹 Find URL by short code (or alias)
    public ShortenResponse findByCode(String code) {
        UrlMapping urlMapping = repository.findByShortCodeAndActiveTrue(code)
                .orElseThrow(() -> new NotFoundException("Short URL not found or inactive"));
        return new ShortenResponse(code, BASE_URL + code, urlMapping.getOriginalUrl());
    }

    // 🔹 Get all URLs for current user
    public List<ShortenResponse> getUrlsForCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);

        List<UrlMapping> urls = repository.findAllByUser(user);
        return urls.stream()
                .map(url -> new ShortenResponse(
                        url.getShortCode(),
                        BASE_URL + (url.getCustomAlias() != null ? url.getCustomAlias() : url.getShortCode()),
                        url.getOriginalUrl()))
                .collect(Collectors.toList());
    }

    // 🔹 Get original URL by short code (redirect logic)
    public String getOriginalUrlByCode(String code) {
        UrlMapping urlMapping = repository.findByShortCodeAndActiveTrue(code)
                .orElseThrow(() -> new NotFoundException("Short URL not found or inactive"));
        return urlMapping.getOriginalUrl();
    }
}
