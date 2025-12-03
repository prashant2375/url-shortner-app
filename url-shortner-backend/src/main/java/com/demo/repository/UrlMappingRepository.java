package com.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.demo.entity.UrlMapping;
import com.demo.entity.User;

import java.util.List;
import java.util.Optional;

public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

    // Find by system-generated short code
    Optional<UrlMapping> findByShortCode(String shortCode);
    boolean existsByShortCode(String shortCode);

    // Find only active records by short code
    Optional<UrlMapping> findByShortCodeAndActiveTrue(String shortCode);

    // Find all URLs created by a specific user
    List<UrlMapping> findAllByUser(User user);

    // 🔹 New: Find by custom alias
    Optional<UrlMapping> findByCustomAlias(String customAlias);

    // 🔹 New: Check if alias already exists
    boolean existsByCustomAlias(String customAlias);
}
