package com.erico.dpayment.payment.repositories.UserRepository;

import com.erico.dpayment.payment.mappers.UserMapper;
import com.erico.dpayment.payment.models.User;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final JdbcTemplate jdbcTemplate;
    private final UserMapper userMapper = new UserMapper();

    @Override
    public List<User> findAll() {
        String sql =
                """
                    SELECT * FROM dpayment.users
                    ORDER BY created_at, id
                """;

        return jdbcTemplate.query(sql, userMapper);
    }

    @Override
    public Optional<User> findById(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.users WHERE id = ?
                """;

        return jdbcTemplate.query(sql, userMapper, id)
                .stream()
                .findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql =
                """
                    SELECT * FROM dpayment.users
                    WHERE lower(username) = lower(?)
                """;

        return jdbcTemplate.query(sql, userMapper, username)
                .stream()
                .findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql =
                """
                    SELECT * FROM dpayment.users
                    WHERE lower(email) = lower(?)
                """;

        return jdbcTemplate.query(sql, userMapper, email)
                .stream()
                .findFirst();
    }

    @Override
    public boolean existsByUsernameIgnoreCase(String username) {
        String sql =
                """
                    SELECT EXISTS (
                        SELECT 1 FROM dpayment.users
                        WHERE lower(username) = lower(?)
                    )
                """;

        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, username);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean existsByEmailIgnoreCase(String email) {
        String sql =
                """
                    SELECT EXISTS (
                        SELECT 1 FROM dpayment.users
                        WHERE lower(email) = lower(?)
                    )
                """;

        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, email);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public User addNewUser(User user) {
        String sql =
                """
                    INSERT INTO dpayment.users
                        (id, username, email, hashed_password, phone_number, status)
                    VALUES
                        (COALESCE(?::uuid, gen_random_uuid()), ?, ?, ?, ?, COALESCE(?, 'ACTIVE'))
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                userMapper,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getHashedPassword(),
                user.getPhoneNumber(),
                user.getStatus() != null ? user.getStatus().name() : null
        );
    }

    @Override
    public User updateUser(User user) {
        String sql =
                """
                    UPDATE dpayment.users
                    SET username = ?,
                        email = ?,
                        hashed_password = ?,
                        phone_number = ?,
                        status = COALESCE(?, status),
                        updated_at = CURRENT_TIMESTAMP
                    WHERE id = ?
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                userMapper,
                user.getUsername(),
                user.getEmail(),
                user.getHashedPassword(),
                user.getPhoneNumber(),
                user.getStatus() != null ? user.getStatus().name() : null,
                user.getId()
        );
    }

    @Override
    public void deleteUser(UUID id) {
        String sql =
                """
                    DELETE FROM dpayment.users WHERE id = ?
                """;

        jdbcTemplate.update(sql, id);
    }

}
