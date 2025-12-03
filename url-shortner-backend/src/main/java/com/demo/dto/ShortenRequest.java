package com.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ShortenRequest {

    @NotBlank
    @Size(min = 8, max = 2048)
    private String originalUrl;

    /** Optional custom alias chosen by user (e.g. "my-link") */
    @Size(min = 3, max = 64, message = "Custom alias must be between 3 and 64 characters")
    private String customAlias;

    // 🔹 Getters and Setters
    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public String getCustomAlias() {
        return customAlias;
    }

    public void setCustomAlias(String customAlias) {
        this.customAlias = customAlias;
    }
}
