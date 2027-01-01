package com.erico.dpayment.payment.dtos.User;

import com.erico.dpayment.payment.enums.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "Status wajib diisi")
        UserStatus status
) {
}
