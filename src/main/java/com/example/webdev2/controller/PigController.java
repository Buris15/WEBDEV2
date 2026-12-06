package com.example.webdev2.controller;

import com.example.webdev2.dto.CreatePigRequest;
import com.example.webdev2.dto.PigDTO;
import com.example.webdev2.dto.PatchPigRequest;
import com.example.webdev2.dto.UpdatePigRequest;
import com.example.webdev2.service.PigService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/pigs")
public class PigController {

    private final PigService pigService;

    public PigController(PigService pigService) {
        this.pigService = pigService;
    }

    // GET ALL: GET /api/pigs?page=0&size=20&sort=id&direction=asc&breed=Landrace
    @GetMapping
    public ResponseEntity<Page<PigDTO>> getAllPigs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String breed) {

        return ResponseEntity.ok(
                pigService.findAll(page, size, sort, direction, breed));
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<PigDTO> getPigById(@PathVariable Long id) {
        return ResponseEntity.ok(pigService.findById(id));
    }

    // POST
    @PostMapping
    public ResponseEntity<PigDTO> createPig(
            @Valid @RequestBody CreatePigRequest request) {

        PigDTO created = pigService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<PigDTO> updatePig(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePigRequest request) {

        return ResponseEntity.ok(pigService.update(id, request));
    }

    // PATCH
    @PatchMapping("/{id}")
    public ResponseEntity<PigDTO> patchPig(
            @PathVariable Long id,
            @Valid @RequestBody PatchPigRequest request) {

        return ResponseEntity.ok(pigService.patch(id, request));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePig(@PathVariable Long id) {
        pigService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
