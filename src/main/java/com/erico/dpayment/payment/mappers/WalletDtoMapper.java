package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.dtos.Wallet.CreateWalletRequest;
import com.erico.dpayment.payment.dtos.Wallet.WalletResponse;
import com.erico.dpayment.payment.models.Wallet;

public final class WalletDtoMapper {

    private WalletDtoMapper() {
    }

    public static WalletResponse toResponse(Wallet wallet) {
        return new WalletResponse(
                wallet.getId(),
                wallet.getOwner(),
                wallet.getBalance(),
                wallet.getCreatedAt(),
                wallet.getUpdatedAt()
        );
    }

    public static Wallet toModel(CreateWalletRequest request) {
        return Wallet.builder()
                .owner(request.ownerId())
                .balance(request.balance())
                .build();
    }

}
