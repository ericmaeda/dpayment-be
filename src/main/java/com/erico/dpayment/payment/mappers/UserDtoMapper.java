package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.dtos.User.CreateUserRequest;
import com.erico.dpayment.payment.dtos.User.UpdateUserRequest;
import com.erico.dpayment.payment.dtos.User.UserResponse;
import com.erico.dpayment.payment.models.User;

public final class UserDtoMapper {

    private UserDtoMapper() {
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public static User toModel(CreateUserRequest request) {
        return User.builder()
                .username(request.username())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .build();
    }

    public static User toModel(UpdateUserRequest request) {
        return User.builder()
                .username(request.username())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .build();
    }

}
