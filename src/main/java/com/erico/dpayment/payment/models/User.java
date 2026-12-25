package com.erico.dpayment.payment.models;

import com.erico.dpayment.payment.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.Id;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @NotNull
    private UUID id;

    private String username;

    private String hashedPassword;

    @Email
    private String email;

    private String phoneNumber;

    private UserStatus status;

    private Wallet wallet;

    private List<Order> orders;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
