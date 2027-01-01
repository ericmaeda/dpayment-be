package com.erico.dpayment.payment.dtos.User;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "Username wajib diisi")
        @Size(max = 50, message = "Username maksimal 50 karakter")
        String username,

        @NotBlank(message = "Email wajib diisi")
        @Email(message = "Format email tidak valid")
        @Size(max = 255, message = "Email maksimal 255 karakter")
        String email,

        @Size(max = 30, message = "Nomor telepon maksimal 30 karakter")
        String phoneNumber
) {
}
