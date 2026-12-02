package com.webinar.customer_service.controller;

import com.webinar.customer_service.dto.GenericResponse;
import com.webinar.customer_service.dto.UserResponse;
import com.webinar.customer_service.exception.CustomException;
import com.webinar.customer_service.service.IUserService;
import com.webinar.customer_service.service.IUserVulnerableService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IUserService userService;
    @MockitoBean
    private IUserVulnerableService userVulnerableService;

    private final UserResponse john =
            new UserResponse(1L, "John Doe", "john@example.com", "secret", "Jakarta");

    @Test
    void getAll_returns200() throws Exception {
        when(userService.getAll()).thenReturn(new GenericResponse<>(List.of(john)));

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data[0].email").value("john@example.com"));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(userService.getById(99L)).thenThrow(
                new CustomException("User not found with userId 99", "USER NOT FOUND", HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/v1/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.data.title").value("USER NOT FOUND"));
    }

    @Test
    void createUser_validRequest_returns201() throws Exception {
        when(userService.createUser(any())).thenReturn(new GenericResponse<>(john));

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"John Doe","email":"john@example.com",
                                 "password":"secret","address":"Jakarta"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void createUser_invalidEmail_returns400WithViolation() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"John Doe","email":"not-an-email",
                                 "password":"secret","address":"Jakarta"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.data.violations.email").exists());

        verify(userService, never()).createUser(any());
    }

    @Test
    void createUser_blankFields_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.violations.name").exists())
                .andExpect(jsonPath("$.data.violations.password").exists());
    }
}
