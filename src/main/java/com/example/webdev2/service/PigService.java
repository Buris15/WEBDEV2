package com.example.webdev2.service;

import com.example.webdev2.dto.CreatePigRequest;
import com.example.webdev2.dto.PigDTO;
import com.example.webdev2.dto.PatchPigRequest;
import com.example.webdev2.dto.UpdatePigRequest;
import com.example.webdev2.entity.Pig;
import com.example.webdev2.exception.ResourceNotFoundException;
import com.example.webdev2.repository.PigRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class PigService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "tagNumber", "name", "breed", "weightKg");

    private final PigRepository pigRepository;

    public PigService(PigRepository pigRepository) {
        this.pigRepository = pigRepository;
    }

    public PigDTO toDTO(Pig pig) {
        return new PigDTO(
                pig.getId(),
                pig.getTagNumber(),
                pig.getName(),
                pig.getBreed(),
                pig.getWeightKg());
    }

    // GET ALL: returns a paginated page and optionally filters by breed.
    public Page<PigDTO> findAll(
            int page,
            int size,
            String sort,
            String direction,
            String breed) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be zero or greater");
        }

        if (size < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be at least 1");
        }

        int pageSize = Math.min(size, MAX_PAGE_SIZE);

        String sortField = sort;
        String sortDirection = direction;

        // Also accept Spring-style sort values such as name,asc.
        if (sort != null && sort.contains(",")) {
            String[] sortParts = sort.split(",");
            if (sortParts.length != 2) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Sort must use the format field or field,asc/desc");
            }
            sortField = sortParts[0].trim();
            sortDirection = sortParts[1].trim();
        }

        if (sortField == null || !ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported sort field. Allowed fields: id, tagNumber, name, breed, weightKg");
        }

        Sort.Direction sortOrder;
        try {
            sortOrder = Sort.Direction.fromString(sortDirection);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc");
        }

        Pageable pageable = PageRequest.of(
                page,
                pageSize,
                Sort.by(sortOrder, sortField));

        Page<Pig> pigs;
        if (breed == null || breed.isBlank()) {
            pigs = pigRepository.findAll(pageable);
        } else {
            pigs = pigRepository.findByBreedContainingIgnoreCase(
                    breed.trim(), pageable);
        }

        return pigs.map(this::toDTO);
    }

    // GET BY ID
    public PigDTO findById(Long id) {
        Pig pig = pigRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pig with ID " + id + " was not found"));
        return toDTO(pig);
    }

    // POST: CREATE
    public PigDTO create(CreatePigRequest request) {

        if (pigRepository.existsByTagNumber(request.getTagNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Pig tag number already exists");
        }

        Pig pig = new Pig();
        pig.setTagNumber(request.getTagNumber());
        pig.setName(request.getName());
        pig.setBreed(request.getBreed());
        pig.setWeightKg(request.getWeightKg());

        return toDTO(pigRepository.save(pig));
    }

    // PUT: FULL UPDATE
    public PigDTO update(Long id, UpdatePigRequest request) {

        if (request.getTagNumber() == null || request.getTagNumber().isBlank()
                || request.getName() == null || request.getName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tag number and name are required for a full update");
        }

        Pig pig = pigRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pig with ID " + id + " was not found"));

        if (pigRepository.existsByTagNumberAndIdNot(request.getTagNumber(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Pig tag number already exists");
        }

        pig.setTagNumber(request.getTagNumber());
        pig.setName(request.getName());
        pig.setBreed(request.getBreed());
        pig.setWeightKg(request.getWeightKg());

        return toDTO(pigRepository.save(pig));
    }

    // PATCH: PARTIAL UPDATE
    public PigDTO patch(Long id, PatchPigRequest request) {

        if (request.getTagNumber() == null
                && request.getName() == null
                && request.getBreed() == null
                && request.getWeightKg() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one field must be provided");
        }

        Pig pig = pigRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pig with ID " + id + " was not found"));

        if (request.getTagNumber() != null) {
            if (request.getTagNumber().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Tag number cannot be blank");
            }
            if (pigRepository.existsByTagNumberAndIdNot(request.getTagNumber(), id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Pig tag number already exists");
            }
            pig.setTagNumber(request.getTagNumber());
        }

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Name cannot be blank");
            }
            pig.setName(request.getName());
        }

        if (request.getBreed() != null) {
            pig.setBreed(request.getBreed());
        }

        if (request.getWeightKg() != null) {
            pig.setWeightKg(request.getWeightKg());
        }

        return toDTO(pigRepository.save(pig));
    }

    // DELETE
    public void delete(Long id) {
        Pig pig = pigRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pig with ID " + id + " was not found"));
        pigRepository.delete(pig);
    }
}
