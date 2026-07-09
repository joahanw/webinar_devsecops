package com.webinar.customer_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(
        name="UserRequest",
        description = "User request object"
)
public record UserRequest(

        @Schema(
                name = "name",
                description = "username of the user",
                example = "John Doe"
        )
        @NotBlank(message = "Name cannot be null or empty")
        String name,

        @Schema(
                name = "email",
                description = "email of the user",
                example = "john.doe@example.com"
        )
        @NotBlank(message = "Email cannot be null or empty")
        @Email(message = "Invalid email format")
        String email,

        @Schema(
                name = "password",
                description = "password of the user",
                example = "password123"
        )
        @NotBlank(message = "Password cannot be null or empty")
        String password,

        @Schema(
                name = "address",
                description = "address of the user",
                example = "Jakarta, Indonesia"
        )
        @NotBlank(message = "Address cannot be null or empty")
        String address
) {
}
