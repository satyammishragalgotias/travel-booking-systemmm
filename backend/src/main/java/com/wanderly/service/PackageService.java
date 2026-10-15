package com.wanderly.service;

import com.wanderly.dto.PackageResponse;
import com.wanderly.exception.ResourceNotFoundException;
import com.wanderly.model.TourPackage;
import com.wanderly.repository.PackageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PackageService {

    private final PackageRepository packageRepository;

    public PackageService(PackageRepository packageRepository) {
        this.packageRepository = packageRepository;
    }

    public List<PackageResponse> searchPackages(String destination, Double maxPrice) {
        return packageRepository.search(destination, maxPrice).stream()
                .map(PackageResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public PackageResponse getPackageById(Long id) {
        TourPackage p = packageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tour package not found with id: " + id));
        return PackageResponse.fromEntity(p);
    }
}
