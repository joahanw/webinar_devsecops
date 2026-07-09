package com.webinar.customer_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
public class GenericResponse <T>{
    private String status = CommonStatus.SUCCESS.name();
    private T data;
    private Instant timestamp = Instant.now();

    public GenericResponse(T data) {
        this.data = data;
    }

    public GenericResponse(String status, T data) {
        this.data = data;
        this.status = status;
    }
}
