package com.erico.dpayment.payment.services.UserService;

import com.erico.dpayment.payment.enums.UserStatus;
import com.erico.dpayment.payment.exceptions.DuplicateUserException;
import com.erico.dpayment.payment.exceptions.InactiveUserException;
import com.erico.dpayment.payment.exceptions.UserNotFoundException;
import com.erico.dpayment.payment.models.User;
import com.erico.dpayment.payment.repositories.UserRepository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(UUID id) {
        requireId(id);
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username wajib diisi");
        }
        return userRepository.findByUsername(username.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email wajib diisi");
        }
        return userRepository.findByEmail(email.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(UUID id) {
        requireId(id);
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User dengan id " + id + " tidak ditemukan"));
    }

    @Override
    @Transactional
    public User addNewUser(User user) {
        validateUserFields(user, true);
        return saveNewUser(user);
    }

    @Override
    @Transactional
    public User addNewUser(User user, String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password wajib diisi");
        }
        if (rawPassword.length() > 100) {
            throw new IllegalArgumentException("Password maksimal 100 karakter");
        }
        if (user == null) {
            throw new IllegalArgumentException("User wajib diisi");
        }
        user.setHashedPassword(passwordEncoder.encode(rawPassword));
        return addNewUser(user);
    }

    private User saveNewUser(User user) {
        String username = normalizeUsername(user.getUsername());
        String email = normalizeEmail(user.getEmail());

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateUserException("Username sudah digunakan: " + username);
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateUserException("Email sudah digunakan: " + email);
        }

        user.setUsername(username);
        user.setEmail(email);
        if (user.getStatus() == null) {
            user.setStatus(UserStatus.ACTIVE);
        }

        try {
            return userRepository.addNewUser(user);
        } catch (DuplicateKeyException e) {
            throw new DuplicateUserException("Username atau email sudah digunakan", e);
        }
    }

    @Override
    @Transactional
    public User updateUser(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("Id user wajib diisi");
        }
        User existing = getById(user.getId());
        validateUserFields(user, false);

        user.setUsername(normalizeUsername(user.getUsername()));
        user.setEmail(normalizeEmail(user.getEmail()));
        if (user.getStatus() == null) {
            user.setStatus(existing.getStatus());
        }
        if (user.getHashedPassword() == null || user.getHashedPassword().isBlank()) {
            user.setHashedPassword(existing.getHashedPassword());
        }

        try {
            return userRepository.updateUser(user);
        } catch (DuplicateKeyException e) {
            throw new DuplicateUserException("Username atau email sudah digunakan", e);
        }
    }

    @Override
    @Transactional
    public User updateStatus(UUID id, UserStatus status) {
        requireId(id);
        if (status == null) {
            throw new IllegalArgumentException("Status user wajib diisi");
        }

        User user = getById(id);
        user.setStatus(status);
        return userRepository.updateUser(user);
    }

    @Override
    @Transactional
    public User activateUser(UUID id) {
        return updateStatus(id, UserStatus.ACTIVE);
    }

    @Override
    @Transactional
    public User suspendUser(UUID id) {
        return updateStatus(id, UserStatus.SUSPENDED);
    }

    @Override
    @Transactional
    public User deactivateUser(UUID id) {
        return updateStatus(id, UserStatus.DEACTIVATED);
    }

    @Override
    @Transactional(readOnly = true)
    public User requireActiveUser(UUID id) {
        User user = getById(id);
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new InactiveUserException(
                    "User " + id + " tidak aktif (status: " + user.getStatus() + ")"
            );
        }
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActive(UUID id) {
        requireId(id);
        return userRepository.findById(id)
                .map(user -> user.getStatus() == UserStatus.ACTIVE)
                .orElse(false);
    }

    @Override
    @Transactional
    public void deleteUser(UUID id) {
        requireId(id);
        getById(id);

        try {
            userRepository.deleteUser(id);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "User tidak dapat dihapus karena masih memiliki data terkait",
                    e
            );
        }
    }

    private void requireId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Id user wajib diisi");
        }
    }

    private void validateUserFields(User user, boolean requirePassword) {
        if (user == null) {
            throw new IllegalArgumentException("User wajib diisi");
        }
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username wajib diisi");
        }
        if (user.getUsername().trim().length() > 50) {
            throw new IllegalArgumentException("Username maksimal 50 karakter");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email wajib diisi");
        }
        if (user.getEmail().trim().length() > 255) {
            throw new IllegalArgumentException("Email maksimal 255 karakter");
        }
        if (!user.getEmail().trim().contains("@")) {
            throw new IllegalArgumentException("Format email tidak valid");
        }
        if (requirePassword
                && (user.getHashedPassword() == null || user.getHashedPassword().isBlank())) {
            throw new IllegalArgumentException("Hashed password wajib diisi");
        }
        if (user.getPhoneNumber() != null && user.getPhoneNumber().length() > 30) {
            throw new IllegalArgumentException("Nomor telepon maksimal 30 karakter");
        }
    }

    private String normalizeUsername(String username) {
        return username.trim();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

}
