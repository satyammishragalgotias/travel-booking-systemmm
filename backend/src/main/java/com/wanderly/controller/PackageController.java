package com.wanderly.controller;

import com.wanderly.dto.PackageResponse;
import com.wanderly.service.PackageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for browsing and filtering curated tour packages.
 */
@RestController
@RequestMapping("/api/packages")
public class PackageController {

    private final PackageService packageService;

    public PackageController(PackageService packageService) {
        this.packageService = packageService;
    }

    /** Searches tour packages with optional destination keyword and maximum price filters. */
    @GetMapping
    public ResponseEntity<List<PackageResponse>> getPackages(
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Double maxPrice) {
        return ResponseEntity.ok(packageService.searchPackages(destination, maxPrice));
    }

    /** Retrieves detailed information for a single tour package by ID. */
    @GetMapping("/{id}")
    public ResponseEntity<PackageResponse> getPackageById(@PathVariable Long id) {
        return ResponseEntity.ok(packageService.getPackageById(id));
    }
}
