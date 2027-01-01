package com.erico.dpayment.payment.services.DebitService;

import com.erico.dpayment.payment.models.Debit;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DebitService {

    List<Debit> findAll();

    Optional<Debit> findById(UUID id);

    Debit getById(UUID id);

    Optional<Debit> findByPaymentId(UUID paymentId);

    Debit getByPaymentId(UUID paymentId);

    Debit createDebit(Debit debit);

    Debit updateDebit(Debit debit);

    void deleteDebit(UUID id);

}
