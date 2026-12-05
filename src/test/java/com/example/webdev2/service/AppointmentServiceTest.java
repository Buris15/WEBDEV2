package com.example.webdev2.service;

import com.example.webdev2.dto.AppointmentResponse;
import com.example.webdev2.dto.AppointmentWriteRequest;
import com.example.webdev2.entity.Pet;
import com.example.webdev2.entity.VetAvailability;
import com.example.webdev2.entity.VetAvailabilityId;
import com.example.webdev2.entity.Veterinarian;
import com.example.webdev2.repository.AppointmentRepository;
import com.example.webdev2.repository.PetRepository;
import com.example.webdev2.repository.VetAvailabilityRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    @Mock AppointmentRepository appointmentRepository;
    @Mock PetRepository petRepository;
    @Mock VetAvailabilityRepository availabilityRepository;
    @InjectMocks AppointmentService appointmentService;

    private final LocalDate testDate = LocalDate.now().plusDays(7);

    private VetAvailability slot(int total, int available) {
        Veterinarian vet = new Veterinarian();
        vet.setId(93001L);
        vet.setFirstName("Ivy");
        vet.setLastName("Tester");
        VetAvailability slot = new VetAvailability();
        slot.setId(new VetAvailabilityId(93001L, testDate));
        slot.setVeterinarian(vet);
        slot.setTotalSlots(total);
        slot.setAvailableSlots(available);
        return slot;
    }

    @Test
    void bookingRejectsMissingSchedule() {
        when(availabilityRepository.lockByVetAndDate(93001L, testDate)).thenReturn(Optional.empty());
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> appointmentService.bookAppointment(new AppointmentWriteRequest(testDate, "checkup", 92001L, 93001L)));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(availabilityRepository, never()).saveAndFlush(any(VetAvailability.class));
        verifyNoInteractions(petRepository, appointmentRepository);
    }

    @Test
    void bookingRejectsWhenNoCapacityRemains() {
        VetAvailability slot = slot(1, 0);
        when(availabilityRepository.lockByVetAndDate(93001L, testDate)).thenReturn(Optional.of(slot));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> appointmentService.bookAppointment(new AppointmentWriteRequest(testDate, "checkup", 92001L, 93001L)));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(availabilityRepository, never()).saveAndFlush(any(VetAvailability.class));
        verifyNoInteractions(petRepository, appointmentRepository);
    }

    @Test
    void bookingConsumesOneSlotAndPersistsAppointment() {
        VetAvailability slot = slot(1, 1);
        Pet pet = new Pet();
        pet.setId(92001L);
        pet.setName("Integration Pet");
        when(availabilityRepository.lockByVetAndDate(93001L, testDate)).thenReturn(Optional.of(slot));
        when(availabilityRepository.saveAndFlush(any(VetAvailability.class))).thenAnswer(inv -> inv.getArgument(0));
        when(petRepository.findById(92001L)).thenReturn(Optional.of(pet));
        when(appointmentRepository.saveAndFlush(any())).thenAnswer(inv -> {
            var saved = inv.<com.example.webdev2.entity.Appointment>getArgument(0);
            saved.setId(95001L);
            return saved;
        });

        AppointmentResponse response = appointmentService.bookAppointment(
                new AppointmentWriteRequest(testDate, "  checkup  ", 92001L, 93001L));

        assertEquals(0, slot.getAvailableSlots());
        assertEquals(95001L, response.id());
        assertEquals("checkup", response.reasonForVisit());
        assertEquals("Integration Pet", response.petName());
        assertEquals("Ivy Tester", response.veterinarianName());
        verify(availabilityRepository).saveAndFlush(slot);
        verify(appointmentRepository).saveAndFlush(any());
    }

    @Test
    void missingPetOccursAfterSlotWriteAndPropagatesFailureForTransactionRollback() {
        VetAvailability slot = slot(1, 1);
        when(availabilityRepository.lockByVetAndDate(93001L, testDate)).thenReturn(Optional.of(slot));
        when(availabilityRepository.saveAndFlush(any(VetAvailability.class))).thenAnswer(inv -> inv.getArgument(0));
        when(petRepository.findById(999999L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> appointmentService.bookAppointment(
                        new AppointmentWriteRequest(testDate, "rollback test", 999999L, 93001L)));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        assertEquals(0, slot.getAvailableSlots());
        verify(availabilityRepository).saveAndFlush(slot);
        verify(appointmentRepository, never()).saveAndFlush(any());
        // This is a mocked service test. The independent MySQL integration test proves rollback.
    }
}
