package com.erico.dpayment.payment.dtos.User;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Username wajib diisi")
        @Size(max = 50, message = "Username maksimal 50 karakter")
        String username,

        @NotBlank(message = "Email wajib diisi")
        @Email(message = "Format email tidak valid")
        @Size(max = 255, message = "Email maksimal 255 karakter")
        String email,

        @NotBlank(message = "Password wajib diisi")
        @Size(max = 100, message = "Password maksimal 100 karakter")
        String password,

        @Size(max = 30, message = "Nomor telepon maksimal 30 karakter")
        String phoneNumber
) {
}
