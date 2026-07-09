package com.webinar.customer_service.mapper;

import com.webinar.customer_service.dto.UserRequest;
import com.webinar.customer_service.dto.UserResponse;
import com.webinar.customer_service.entity.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper implements GenericResponseMapper<User, UserRequest, UserResponse> {

    @Override
    public User requestToModel(UserRequest request) {
        return new User(
                null,
                request.name(),
                request.email(),
                request.password(),
                request.address()
        );
    }

    @Override
    public UserResponse modelToResponse(User model) {
        return new UserResponse(
                model.getId(),
                model.getName(),
                model.getEmail(),
                model.getPassword(),
                model.getAddress()
        );
    }

    @Override
    public List<UserResponse> modelListToResponseList(List<User> model) {
        return model.stream()
                .map(this::modelToResponse)
                .toList();
    }
}
