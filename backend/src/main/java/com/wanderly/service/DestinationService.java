package com.wanderly.service;

import com.wanderly.dto.DestinationResponse;
import com.wanderly.exception.ResourceNotFoundException;
import com.wanderly.model.Destination;
import com.wanderly.repository.DestinationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DestinationService {

    private final DestinationRepository destinationRepository;

    public DestinationService(DestinationRepository destinationRepository) {
        this.destinationRepository = destinationRepository;
    }

    public List<DestinationResponse> getAllDestinations() {
        return destinationRepository.findAll().stream()
                .map(DestinationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public DestinationResponse getDestinationById(Long id) {
        Destination d = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with id: " + id));
        return DestinationResponse.fromEntity(d);
    }
}
