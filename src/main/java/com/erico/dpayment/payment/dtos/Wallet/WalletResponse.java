package com.erico.dpayment.payment.dtos.Wallet;

import java.time.OffsetDateTime;
import java.util.UUID;

public record WalletResponse(
        UUID id,
        UUID owner,
        Long balance,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
