package com.webinar.customer_service.service;

import com.webinar.customer_service.dto.GenericResponse;
import com.webinar.customer_service.dto.UserResponse;

import java.util.List;

public interface IUserVulnerableService {

    GenericResponse<List<UserResponse>> sqlInjection(String name);
    GenericResponse<String> hardCodedCredentials();
    GenericResponse<String> generateToken();

}
