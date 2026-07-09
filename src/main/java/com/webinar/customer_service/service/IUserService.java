package com.webinar.customer_service.service;

import com.webinar.customer_service.dto.GenericResponse;
import com.webinar.customer_service.dto.UserRequest;
import com.webinar.customer_service.dto.UserResponse;
import com.webinar.customer_service.entity.User;

import java.util.List;

public interface IUserService {

    /**
     * Get all users
     * @return GenericResponse<UserResponse>
     */
    GenericResponse<List<UserResponse>> getAll();

    /**
     * Get user by id
     * @param id
     * @return GenericResponse<UserResponse>
     */
    GenericResponse<UserResponse> getById(Long id);

    /**
     * Create user
     * @param request
     * @return GenericResponse<UserResponse>
     */
    GenericResponse<UserResponse> createUser(UserRequest request);

    /**
     * Update user
     * @param id
     * @param request
     * @return GenericResponse<UserResponse>
     */
    GenericResponse<UserResponse> updateUser(Long id, UserRequest request);

    /**
     * Delete user
     * @param id
     * @return GenericResponse<UserResponse>
     */
    GenericResponse<UserResponse> deleteUser(Long id);
}
