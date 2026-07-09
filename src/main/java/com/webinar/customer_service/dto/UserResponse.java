package com.webinar.customer_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name="UserResponse",
        description = "User response object"
)
public record UserResponse(
        @Schema(
                name = "id",
                description = "id of the user",
                example = "1"
        )
        Long id,

        @Schema(
                name = "name",
                description = "username of the user",
                example = "John Doe"
        )
        String name,

        @Schema(
                name = "email",
                description = "email of the user",
                example = "john.doe@example.com"
        )
        String email,

        @Schema(
                name = "password",
                description = "password of the user",
                example = "password123"
        )
        String password,

        @Schema(
                name = "address",
                description = "address of the user",
                example = "Jakarta, Indonesia"
        )
        String address
) {
}
