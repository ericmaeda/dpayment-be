package com.erico.dpayment.payment.mappers;

import com.erico.dpayment.payment.dtos.Debit.CreateDebitRequest;
import com.erico.dpayment.payment.dtos.Debit.DebitResponse;
import com.erico.dpayment.payment.dtos.Debit.UpdateDebitRequest;
import com.erico.dpayment.payment.models.Debit;

public final class DebitDtoMapper {

    private DebitDtoMapper() {
    }

    public static DebitResponse toResponse(Debit debit) {
        return new DebitResponse(
                debit.getId(),
                debit.getPaymentId(),
                debit.getAmount(),
                debit.getBalanceBefore(),
                debit.getBalanceAfter(),
                debit.getCreatedAt()
        );
    }

    public static Debit toModel(CreateDebitRequest request) {
        return Debit.builder()
                .paymentId(request.paymentId())
                .amount(request.amount())
                .balanceBefore(request.balanceBefore())
                .balanceAfter(request.balanceAfter())
                .build();
    }

    public static Debit toModel(UpdateDebitRequest request) {
        return Debit.builder()
                .paymentId(request.paymentId())
                .amount(request.amount())
                .balanceBefore(request.balanceBefore())
                .balanceAfter(request.balanceAfter())
                .build();
    }

}
