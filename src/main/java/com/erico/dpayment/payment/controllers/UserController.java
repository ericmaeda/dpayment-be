package com.erico.dpayment.payment.controllers;

import com.erico.dpayment.payment.dtos.User.CreateUserRequest;
import com.erico.dpayment.payment.dtos.User.UpdateUserRequest;
import com.erico.dpayment.payment.dtos.User.UpdateUserStatusRequest;
import com.erico.dpayment.payment.dtos.User.UserResponse;
import com.erico.dpayment.payment.exceptions.UserNotFoundException;
import com.erico.dpayment.payment.mappers.UserDtoMapper;
import com.erico.dpayment.payment.models.User;
import com.erico.dpayment.payment.services.UserService.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<UserResponse> findAll() {
        return userService.findAll()
                .stream()
                .map(UserDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable UUID id) {
        return UserDtoMapper.toResponse(userService.getById(id));
    }

    @GetMapping("/username/{username}")
    public UserResponse findByUsername(@PathVariable String username) {
        return userService.findByUsername(username)
                .map(UserDtoMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(
                        "User dengan username " + username + " tidak ditemukan"
                ));
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        User user = UserDtoMapper.toModel(request);
        User created = userService.addNewUser(user, request.password());

        return ResponseEntity
                .created(URI.create("/api/users/" + created.getId()))
                .body(UserDtoMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public UserResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        User user = UserDtoMapper.toModel(request);
        user.setId(id);
        User updated = userService.updateUser(user);
        return UserDtoMapper.toResponse(updated);
    }

    @PatchMapping("/{id}/status")
    public UserResponse updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        User updated = userService.updateStatus(id, request.status());
        return UserDtoMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

}
