package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.enums.UserStatus;
import com.erico.dpayment.payment.models.User;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;

public class UserMapper implements RowMapper<User> {

    @Override
    public User mapRow(ResultSet rs, int rowNum) throws SQLException {
        return User.builder()
                .id(rs.getObject("id", UUID.class))
                .username(rs.getString("username"))
                .email(rs.getString("email"))
                .hashedPassword(rs.getString("hashed_password"))
                .phoneNumber(rs.getString("phone_number"))
                .status(UserStatus.valueOf(rs.getString("status")))
                .createdAt(rs.getObject("created_at", OffsetDateTime.class))
                .updatedAt(rs.getObject("updated_at", OffsetDateTime.class))
                .build();
    }

}
