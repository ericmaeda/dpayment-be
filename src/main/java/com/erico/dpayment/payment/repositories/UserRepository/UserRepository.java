package com.erico.dpayment.payment.repositories.UserRepository;

import com.erico.dpayment.payment.models.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    List<User> findAll();

    Optional<User> findById(UUID id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    User addNewUser(User user);

    User updateUser(User user);

    void deleteUser(UUID id);

}
