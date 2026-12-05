package com.example.webdev2.service;

import com.example.webdev2.dto.PetResponse;
import com.example.webdev2.dto.PetWriteRequest;
import com.example.webdev2.entity.Owner;
import com.example.webdev2.entity.Pet;
import com.example.webdev2.repository.OwnerRepository;
import com.example.webdev2.repository.PetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {
    @Mock PetRepository petRepository;
    @Mock OwnerRepository ownerRepository;
    @InjectMocks PetService petService;

    @Test
    void registerPetTrimsFieldsAndPersistsWithExistingOwner() {
        Owner owner = new Owner();
        owner.setId(1001L);
        when(ownerRepository.findById(1001L)).thenReturn(Optional.of(owner));
        when(petRepository.save(any(Pet.class))).thenAnswer(invocation -> {
            Pet pet = invocation.getArgument(0);
            pet.setId(9205L);
            return pet;
        });

        PetResponse response = petService.registerPet(
                new PetWriteRequest(" MC-W16-001 ", " Toby Test ", " Dog ", " Mixed ", 2, 1001L));

        assertEquals(9205L, response.id());
        assertEquals("MC-W16-001", response.microchipNumber());
        assertEquals("Toby Test", response.name());
        assertEquals("Dog", response.species());
        assertEquals(1001L, response.ownerId());
        verify(petRepository).save(any(Pet.class));
    }

    @Test
    void registerPetRejectsUnknownOwnerBeforeSaving() {
        when(ownerRepository.findById(999999L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> petService.registerPet(
                        new PetWriteRequest("MC-W16-BAD", "Bad Owner", "Dog", "Test", 1, 999999L)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(petRepository, never()).save(any(Pet.class));
    }

    @Test
    void removePetConvertsForeignKeyConflictToConflictResponse() {
        Pet pet = new Pet();
        pet.setId(92001L);
        when(petRepository.findWithOwnerById(92001L)).thenReturn(Optional.of(pet));
        doThrow(new DataIntegrityViolationException("foreign key reference exists"))
                .when(petRepository).flush();

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> petService.removePet(92001L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(petRepository).delete(pet);
        verify(petRepository).flush();
    }
}
