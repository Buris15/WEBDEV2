package com.example.webdev2.integration;

import com.example.webdev2.dto.AppointmentWriteRequest;
import com.example.webdev2.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Real MySQL transaction checks. Enabled only when RUN_MYSQL_IT=true.
 * These tests deliberately have no @Transactional annotation: the service proxy must commit/rollback
 * before JdbcTemplate reads the final state on a separate connection.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("mysql-it")
@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_IT", matches = "true")
class AppointmentTransactionMySqlTest {
    private static final Long TEST_VET_ID = 93001L;
    private static final Long TEST_PET_ID = 92001L;
    private static final LocalDate COMMIT_DATE = LocalDate.of(2099, 1, 10);
    private static final LocalDate ROLLBACK_DATE = LocalDate.of(2099, 1, 11);
    private static final String COMMIT_REASON = "W16 Spring service commit integration";
    private static final String ROLLBACK_REASON = "W16 Spring service rollback integration";

    @Autowired AppointmentService appointmentService;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void verifyDisposableDatabase() {
        String database = jdbc.queryForObject("SELECT DATABASE()", String.class);
        assertEquals("infoman1_vetclinic_test", database,
                "Refusing to run integration mutations outside infoman1_vetclinic_test");
    }

    @Test
    void springManagedServiceCommitsSlotAndAppointmentTogether() {
        resetFixture(COMMIT_DATE, COMMIT_REASON);
        AppointmentWriteRequest request = new AppointmentWriteRequest(
                COMMIT_DATE, COMMIT_REASON, TEST_PET_ID, TEST_VET_ID);

        var created = appointmentService.bookAppointment(request);

        assertNotNull(created.id());
        assertEquals(0, availableSlots(COMMIT_DATE));
        assertEquals(1, appointmentCount(COMMIT_REASON));
    }

    @Test
    void springManagedServiceRollsBackSlotAfterPostWriteMissingPetFailure() {
        resetFixture(ROLLBACK_DATE, ROLLBACK_REASON);
        AppointmentWriteRequest request = new AppointmentWriteRequest(
                ROLLBACK_DATE, ROLLBACK_REASON, 99999999L, TEST_VET_ID);

        assertThrows(ResponseStatusException.class, () -> appointmentService.bookAppointment(request));

        assertEquals(1, availableSlots(ROLLBACK_DATE),
                "The slot decrement must roll back after the pet lookup fails");
        assertEquals(0, appointmentCount(ROLLBACK_REASON),
                "No appointment may remain after the failed service transaction");
    }

    private void resetFixture(LocalDate date, String reason) {
        jdbc.update("DELETE FROM appointment WHERE reason_for_visit = ?", reason);
        int updated = jdbc.update("UPDATE vet_availability SET total_slots=1, available_slots=1 "
                + "WHERE vet_id=? AND availability_date=?", TEST_VET_ID, date);
        assertEquals(1, updated, "Expected the pre-seeded test schedule row to exist");
    }

    private int availableSlots(LocalDate date) {
        return jdbc.queryForObject("SELECT available_slots FROM vet_availability "
                + "WHERE vet_id=? AND availability_date=?", Integer.class, TEST_VET_ID, date);
    }

    private int appointmentCount(String reason) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM appointment WHERE reason_for_visit=?",
                Integer.class, reason);
    }
}
