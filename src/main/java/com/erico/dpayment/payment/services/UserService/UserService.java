package com.erico.dpayment.payment.services.UserService;

import com.erico.dpayment.payment.enums.UserStatus;
import com.erico.dpayment.payment.models.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {

    List<User> findAll();

    Optional<User> findById(UUID id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    User getById(UUID id);

    User addNewUser(User user);

    User addNewUser(User user, String rawPassword);

    User updateUser(User user);

    User updateStatus(UUID id, UserStatus status);

    User activateUser(UUID id);

    User suspendUser(UUID id);

    User deactivateUser(UUID id);

    User requireActiveUser(UUID id);

    boolean isActive(UUID id);

    void deleteUser(UUID id);

}
