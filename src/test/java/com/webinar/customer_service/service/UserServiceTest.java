package com.webinar.customer_service.service;

import com.webinar.customer_service.dto.GenericResponse;
import com.webinar.customer_service.dto.UserRequest;
import com.webinar.customer_service.dto.UserResponse;
import com.webinar.customer_service.entity.User;
import com.webinar.customer_service.exception.CustomException;
import com.webinar.customer_service.mapper.UserMapper;
import com.webinar.customer_service.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private JdbcTemplate jdbcTemplate;
    @Mock
    private EntityManager entityManager;

    private UserService userService;

    private final User john = new User(1L, "John Doe", "john@example.com", "secret", "Jakarta");
    private final UserRequest johnRequest = new UserRequest("John Doe", "john@example.com", "secret", "Jakarta");

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, new UserMapper(), jdbcTemplate, entityManager);
    }

    @Test
    void getAll_returnsAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(john));

        GenericResponse<List<UserResponse>> response = userService.getAll();

        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getData()).hasSize(1);
        assertThat(response.getData().get(0).email()).isEqualTo("john@example.com");
    }

    @Test
    void getById_existingUser_returnsUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(john));

        GenericResponse<UserResponse> response = userService.getById(1L);

        assertThat(response.getData().id()).isEqualTo(1L);
        assertThat(response.getData().name()).isEqualTo("John Doe");
    }

    @Test
    void getById_missingUser_throwsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(99L))
                .isInstanceOf(CustomException.class)
                .satisfies(ex -> assertThat(((CustomException) ex).getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void createUser_savesAndReturnsUser() {
        when(userRepository.save(any(User.class))).thenReturn(john);

        GenericResponse<UserResponse> response = userService.createUser(johnRequest);

        assertThat(response.getData().id()).isEqualTo(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateUser_existingUser_keepsIdAndSaves() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(john));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserRequest update = new UserRequest("John Updated", "john@example.com", "secret", "Bandung");
        GenericResponse<UserResponse> response = userService.updateUser(1L, update);

        assertThat(response.getData().id()).isEqualTo(1L);
        assertThat(response.getData().name()).isEqualTo("John Updated");
        assertThat(response.getData().address()).isEqualTo("Bandung");
    }

    @Test
    void updateUser_missingUser_throwsAndDoesNotSave() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(99L, johnRequest))
                .isInstanceOf(CustomException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUser_existingUser_deletes() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(john));

        GenericResponse<UserResponse> response = userService.deleteUser(1L);

        assertThat(response.getData().id()).isEqualTo(1L);
        verify(userRepository).delete(john);
    }

    @Test
    void deleteUser_missingUser_throwsAndDoesNotDelete() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser(99L))
                .isInstanceOf(CustomException.class);
        verify(userRepository, never()).delete(any());
    }
}
