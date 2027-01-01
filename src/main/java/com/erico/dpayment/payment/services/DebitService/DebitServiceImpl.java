package com.erico.dpayment.payment.services.DebitService;

import com.erico.dpayment.payment.enums.PaymentStatus;
import com.erico.dpayment.payment.exceptions.DebitNotFoundException;
import com.erico.dpayment.payment.exceptions.DuplicateDebitException;
import com.erico.dpayment.payment.exceptions.PaymentAttemptNotFoundException;
import com.erico.dpayment.payment.models.Debit;
import com.erico.dpayment.payment.models.PaymentAttempt;
import com.erico.dpayment.payment.repositories.DebitRepository.DebitRepository;
import com.erico.dpayment.payment.repositories.PaymentAttemptRepository.PaymentAttemptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DebitServiceImpl implements DebitService {

    private final DebitRepository debitRepository;
    private final PaymentAttemptRepository paymentAttemptRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Debit> findAll() {
        return debitRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Debit> findById(UUID id) {
        requireId(id);
        return Optional.ofNullable(debitRepository.findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Debit getById(UUID id) {
        requireId(id);
        Debit debit = debitRepository.findById(id);
        if (debit == null) {
            throw new DebitNotFoundException("Debit dengan id " + id + " tidak ditemukan");
        }
        return debit;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Debit> findByPaymentId(UUID paymentId) {
        requirePaymentId(paymentId);
        return Optional.ofNullable(debitRepository.findByPaymentId(paymentId));
    }

    @Override
    @Transactional(readOnly = true)
    public Debit getByPaymentId(UUID paymentId) {
        requirePaymentId(paymentId);
        Debit debit = debitRepository.findByPaymentId(paymentId);
        if (debit == null) {
            throw new DebitNotFoundException(
                    "Debit untuk payment attempt " + paymentId + " tidak ditemukan"
            );
        }
        return debit;
    }

    @Override
    @Transactional
    public Debit createDebit(Debit debit) {
        validateDebit(debit);
        validatePaymentAttempt(debit);

        try {
            return debitRepository.createDebit(debit);
        } catch (DuplicateKeyException e) {
            throw new DuplicateDebitException(
                    "Payment attempt " + debit.getPaymentId()
                            + " sudah memiliki debit atau order sudah memiliki debit",
                    e
            );
        }
    }

    @Override
    @Transactional
    public Debit updateDebit(Debit debit) {
        if (debit == null || debit.getId() == null) {
            throw new IllegalArgumentException("Id debit wajib diisi");
        }
        getById(debit.getId());
        validateDebit(debit);
        validatePaymentAttempt(debit);

        try {
            debitRepository.updateDebit(debit);
        } catch (DuplicateKeyException e) {
            throw new DuplicateDebitException(
                    "Payment attempt " + debit.getPaymentId()
                            + " sudah memiliki debit atau order sudah memiliki debit",
                    e
            );
        }
        return getById(debit.getId());
    }

    @Override
    @Transactional
    public void deleteDebit(UUID id) {
        requireId(id);
        getById(id);
        debitRepository.deleteDebit(id);
    }

    private void validatePaymentAttempt(Debit debit) {
        PaymentAttempt attempt = paymentAttemptRepository.findById(debit.getPaymentId());
        if (attempt == null) {
            throw new PaymentAttemptNotFoundException(
                    "Payment attempt dengan id " + debit.getPaymentId() + " tidak ditemukan"
            );
        }
        if (attempt.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Debit hanya dapat dibuat dari payment attempt yang berstatus SUCCESS"
            );
        }
        if (!debit.getAmount().equals(attempt.getAmount())) {
            throw new IllegalArgumentException(
                    "Nominal debit harus sama dengan nominal payment attempt: " + attempt.getAmount()
            );
        }
    }

    private void validateDebit(Debit debit) {
        if (debit == null) {
            throw new IllegalArgumentException("Debit wajib diisi");
        }
        requirePaymentId(debit.getPaymentId());
        if (debit.getAmount() == null || debit.getAmount() <= 0) {
            throw new IllegalArgumentException("Nominal debit harus lebih dari 0");
        }
        if (debit.getBalanceBefore() == null || debit.getBalanceBefore() < 0) {
            throw new IllegalArgumentException("Saldo sebelum debit tidak boleh negatif");
        }
        if (debit.getBalanceAfter() == null || debit.getBalanceAfter() < 0) {
            throw new IllegalArgumentException("Saldo setelah debit tidak boleh negatif");
        }
        if (!debit.getBalanceAfter().equals(debit.getBalanceBefore() - debit.getAmount())) {
            throw new IllegalArgumentException(
                    "Saldo setelah debit harus sama dengan saldo sebelum debit dikurangi nominal"
            );
        }
    }

    private void requireId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Id debit wajib diisi");
        }
    }

    private void requirePaymentId(UUID paymentId) {
        if (paymentId == null) {
            throw new IllegalArgumentException("Id payment attempt wajib diisi");
        }
    }

}
