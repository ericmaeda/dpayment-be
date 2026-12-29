package com.erico.dpayment.payment.repositories.DebitRepository;

import com.erico.dpayment.payment.models.Debit;

import java.util.List;
import java.util.UUID;

public interface DebitRepository {

    List<Debit> findAll();

    Debit findById(UUID id);

    Debit findByPaymentId(UUID paymentId);

    void createDebit(Debit debit);

    void updateDebit(Debit debit);

    void deleteDebit(UUID id);

}
