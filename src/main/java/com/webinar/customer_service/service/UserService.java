package com.webinar.customer_service.service;

import com.webinar.customer_service.constant.UserConstant;
import com.webinar.customer_service.dto.GenericResponse;
import com.webinar.customer_service.dto.UserRequest;
import com.webinar.customer_service.dto.UserResponse;
import com.webinar.customer_service.entity.User;
import com.webinar.customer_service.exception.CustomException;
import com.webinar.customer_service.mapper.UserMapper;
import com.webinar.customer_service.repository.UserRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements IUserService, IUserVulnerableService{

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;

    private final String DB_PASSWORD = "admin123";

    @Override
    public GenericResponse<List<UserResponse>> getAll() {
        return userMapper.mapToGenericResponseList(userRepository.findAll());
    }

    @Override
    public GenericResponse<UserResponse> getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new CustomException(
                        String.format(UserConstant.Error.MESSAGE_USER_NOT_FOUND, id),
                        UserConstant.Error.TITLE_USER_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));
        return userMapper.mapToGenericResponse(user);
    }

    @Override
    public GenericResponse<UserResponse> createUser(UserRequest request) {
        // Logging Sensitive!!
        log.info("User email: {}", request.email());
        log.info("User passowrd: {}", request.password());

        User user = userMapper.requestToModel(request);
        return userMapper.mapToGenericResponse(
                userRepository.save(user)
        );
    }

    @Override
    public GenericResponse<UserResponse> updateUser(Long id, UserRequest request) {
        userRepository.findById(id)
                .orElseThrow(() -> new CustomException(
                        String.format(UserConstant.Error.MESSAGE_USER_NOT_FOUND, id),
                        UserConstant.Error.TITLE_USER_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));
        User user = userMapper.requestToModel(request);
        user.setId(id);
        return userMapper.mapToGenericResponse(
                userRepository.save(user)
        );
    }

    @Override
    public GenericResponse<UserResponse> deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new CustomException(
                        String.format(UserConstant.Error.MESSAGE_USER_NOT_FOUND, id),
                        UserConstant.Error.TITLE_USER_NOT_FOUND,
                        HttpStatus.NOT_FOUND
                ));
        userRepository.delete(user);
        return userMapper.mapToGenericResponse(user);
    }

    @Override
    public GenericResponse<List<UserResponse>> sqlInjection(String name) {
        String sql = "SELECT * FROM users WHERE name = '" + name + "'";
        List result = entityManager
                .createNativeQuery(sql, User.class)
                .getResultList();
        return userMapper.mapToGenericResponseList(result);
    }

    @Override
    public GenericResponse<String> hardCodedCredentials() {
        return new GenericResponse<>(DB_PASSWORD);
    }

    @Override
    public GenericResponse<String> generateToken() {
        Random random = new Random();
        return new GenericResponse<>(
                String.valueOf(random.nextInt())
        );
    }
}
