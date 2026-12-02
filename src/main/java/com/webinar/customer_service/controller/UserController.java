package com.webinar.customer_service.controller;

import com.webinar.customer_service.dto.GenericResponse;
import com.webinar.customer_service.dto.UserRequest;
import com.webinar.customer_service.dto.UserResponse;
import com.webinar.customer_service.service.IUserService;
import com.webinar.customer_service.service.IUserVulnerableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(
        name="CRUD REST APIs for user-service",
        description = "CRUD REST APIs for user-service to CREATE, READ, UPDATE, and DELETE user data"
)
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;
    private final IUserVulnerableService userVulnerableService;

    @Operation(
            summary = "Get all users",
            description = "Get all users in the database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved all users"
    )
    @GetMapping
    public ResponseEntity<GenericResponse<List<UserResponse>>> getAll() {
        return ResponseEntity.ok(userService.getAll());
    }

    @Operation(
            summary = "Get user by id",
            description = "Get user by id in the database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved user by id"
    )
    @GetMapping("/{id}")
    public ResponseEntity<GenericResponse<UserResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @Operation(
            summary = "Create User",
            description = "Create user in the database"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Successfully created user"
    )
    @PostMapping
    public ResponseEntity<GenericResponse<UserResponse>> createUser(@RequestBody @Valid UserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createUser(request));
    }

    @Operation(
            summary = "Update User",
            description = "Update user in the database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Successfully updated user"
    )
    @PutMapping("/{id}")
    public ResponseEntity<GenericResponse<UserResponse>> updateUser(@PathVariable Long id,
                                                                    @RequestBody @Valid UserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @Operation(
            summary = "Delete User",
            description = "Delete user in the database"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Successfully deleted user"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<GenericResponse<UserResponse>> deleteUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.deleteUser(id));
    }

//    @GetMapping("/search")
//    public ResponseEntity<GenericResponse<List<UserResponse>>> sqlInjection(@RequestParam String query) {
//        return ResponseEntity.ok(userVulnerableService.sqlInjection(query));
//    }

    @GetMapping("/token")
    public ResponseEntity<GenericResponse<String>> getToken() {
        return ResponseEntity.ok(userVulnerableService.generateToken());
    }

    @GetMapping("/credentials")
    public ResponseEntity<GenericResponse<String>> getCredential() {
        return ResponseEntity.ok(userVulnerableService.hardCodedCredentials());
    }

}
