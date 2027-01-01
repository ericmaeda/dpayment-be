package com.erico.dpayment.payment.repositories.DebitRepository;

import com.erico.dpayment.payment.models.Debit;

import java.util.List;
import java.util.UUID;

public interface DebitRepository {

    List<Debit> findAll();

    Debit findById(UUID id);

    Debit findByPaymentId(UUID paymentId);

    Debit createDebit(Debit debit);

    Debit updateDebit(Debit debit);

    void deleteDebit(UUID id);

}
