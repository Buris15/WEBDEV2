package com.example.webdev2.security;

import com.example.webdev2.controller.AuthController;
import com.example.webdev2.controller.PetController;
import com.example.webdev2.dto.PetResponse;
import com.example.webdev2.dto.PetWriteRequest;
import com.example.webdev2.exception.ApiExceptionHandler;
import com.example.webdev2.service.PetService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, PetController.class})
@Import({SecurityConfig.class, ApiExceptionHandler.class})
class SecurityApiTest {
    private static final String MANAGER_PASSWORD = "ManagerTestPass2026!";
    private static final String READER_PASSWORD = "ReaderTestPass2026!";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired PasswordEncoder passwordEncoder;
    @MockBean UserDetailsService userDetailsService;
    @MockBean PetService petService;

    @BeforeEach
    void configureUsers() {
        when(userDetailsService.loadUserByUsername("clinic_manager"))
                .thenReturn(User.withUsername("clinic_manager")
                        .password(passwordEncoder.encode(MANAGER_PASSWORD)).roles("MANAGER").build());
        when(userDetailsService.loadUserByUsername("clinic_reader"))
                .thenReturn(User.withUsername("clinic_reader")
                        .password(passwordEncoder.encode(READER_PASSWORD)).roles("READER").build());
    }

    @Test
    void anonymousPetReadReturns401() throws Exception {
        mvc.perform(get("/api/pets")).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidPasswordReturns401() throws Exception {
        CsrfContext csrf = fetchCsrf(null);
        mvc.perform(post("/api/auth/login").session(csrf.session())
                        .header(csrf.headerName(), csrf.token())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "clinic_manager")
                        .param("password", "WrongPassword2026!"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void readerCanReadPetList() throws Exception {
        MockHttpSession session = login("clinic_reader", READER_PASSWORD);
        when(petService.getAllPets()).thenReturn(java.util.List.of());
        mvc.perform(get("/api/pets").session(session)).andExpect(status().isOk());
        verify(petService).getAllPets();
    }

    @Test
    void readerCannotCreatePetWhenCsrfIsValid() throws Exception {
        MockHttpSession session = login("clinic_reader", READER_PASSWORD);
        CsrfContext csrf = fetchCsrf(session);
        PetWriteRequest payload = new PetWriteRequest("W16-READER-DENIED", "Reader Denied", "Dog", "Test", 1, 1001L);

        mvc.perform(post("/api/pets").session(csrf.session())
                        .header(csrf.headerName(), csrf.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isForbidden());
        verify(petService, never()).registerPet(any());
    }

    @Test
    void managerCanCreatePetWithValidCsrf() throws Exception {
        MockHttpSession session = login("clinic_manager", MANAGER_PASSWORD);
        CsrfContext csrf = fetchCsrf(session);
        when(petService.registerPet(any())).thenReturn(
                new PetResponse(9205L, "W16-MANAGER-001", "Manager Test", "Dog", "Mixed", 2, 1001L));
        PetWriteRequest payload = new PetWriteRequest("W16-MANAGER-001", "Manager Test", "Dog", "Mixed", 2, 1001L);

        mvc.perform(post("/api/pets").session(csrf.session())
                        .header(csrf.headerName(), csrf.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated());
        verify(petService).registerPet(any());
    }

    @Test
    void managerInvalidPetPayloadReturns400() throws Exception {
        MockHttpSession session = login("clinic_manager", MANAGER_PASSWORD);
        CsrfContext csrf = fetchCsrf(session);
        String invalidPayload = "{\"microchipNumber\":\"W16-BAD-AGE\",\"name\":\"Bad Age\","
                + "\"species\":\"Dog\",\"breed\":\"Test\",\"age\":-1,\"ownerId\":1001}";

        mvc.perform(post("/api/pets").session(csrf.session())
                        .header(csrf.headerName(), csrf.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());
        verify(petService, never()).registerPet(any());
    }


    @Test
    void managerWriteWithoutCsrfTokenReturns403() throws Exception {
        MockHttpSession session = login("clinic_manager", MANAGER_PASSWORD);
        PetWriteRequest payload = new PetWriteRequest("W16-NO-CSRF", "No CSRF", "Dog", "Test", 1, 1001L);

        mvc.perform(post("/api/pets").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isForbidden());
        verify(petService, never()).registerPet(any());
    }

    @Test
    void managerMissingPetReturns404() throws Exception {
        MockHttpSession session = login("clinic_manager", MANAGER_PASSWORD);
        when(petService.getPetById(999999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));

        mvc.perform(get("/api/pets/999999").session(session))
                .andExpect(status().isNotFound());
    }

    @Test
    void readerCanLogoutAndSessionIsInvalidated() throws Exception {
        MockHttpSession session = login("clinic_reader", READER_PASSWORD);
        CsrfContext csrf = fetchCsrf(session);
        mvc.perform(post("/api/auth/logout").session(csrf.session())
                        .header(csrf.headerName(), csrf.token()))
                .andExpect(status().isOk());
        assertTrue(csrf.session().isInvalid(), "Logout should invalidate the server-side session");
        mvc.perform(get("/api/pets")).andExpect(status().isUnauthorized());
    }

    private MockHttpSession login(String username, String password) throws Exception {
        CsrfContext csrf = fetchCsrf(null);
        MvcResult result = mvc.perform(post("/api/auth/login").session(csrf.session())
                        .header(csrf.headerName(), csrf.token())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", username)
                        .param("password", password))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession authenticated = (MockHttpSession) result.getRequest().getSession(false);
        return authenticated != null ? authenticated : csrf.session();
    }

    private CsrfContext fetchCsrf(MockHttpSession existingSession) throws Exception {
        MvcResult result = mvc.perform(get("/api/auth/csrf").session(existingSession == null
                        ? new MockHttpSession() : existingSession))
                .andExpect(status().isOk()).andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session, "CSRF endpoint should establish a server-side session");
        return new CsrfContext(session, body.path("headerName").asText(), body.path("token").asText());
    }

    private record CsrfContext(MockHttpSession session, String headerName, String token) { }
}
