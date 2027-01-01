package com.erico.dpayment.payment.services.PaymentAttemptService;

import com.erico.dpayment.payment.enums.PaymentStatus;
import com.erico.dpayment.payment.exceptions.IdempotencyConflictException;
import com.erico.dpayment.payment.exceptions.OrderNotFoundException;
import com.erico.dpayment.payment.exceptions.PaymentAttemptNotFoundException;
import com.erico.dpayment.payment.exceptions.WalletNotFoundException;
import com.erico.dpayment.payment.models.Order;
import com.erico.dpayment.payment.models.PaymentAttempt;
import com.erico.dpayment.payment.models.Wallet;
import com.erico.dpayment.payment.repositories.OrderRepository.OrderRepository;
import com.erico.dpayment.payment.repositories.PaymentAttemptRepository.PaymentAttemptRepository;
import com.erico.dpayment.payment.repositories.WalletRepository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentAttemptServiceImpl implements PaymentAttemptService {

    private final PaymentAttemptRepository paymentAttemptRepository;
    private final OrderRepository orderRepository;
    private final WalletRepository walletRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PaymentAttempt> findAll() {
        return paymentAttemptRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentAttempt> findByWalletId(UUID walletId) {
        requireId(walletId, "Id wallet");
        return paymentAttemptRepository.findByWalletId(walletId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentAttempt> findByOrderId(UUID orderId) {
        requireId(orderId, "Id order");
        return paymentAttemptRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PaymentAttempt> findById(UUID id) {
        requireId(id, "Id payment attempt");
        return Optional.ofNullable(paymentAttemptRepository.findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentAttempt getById(UUID id) {
        requireId(id, "Id payment attempt");
        PaymentAttempt attempt = paymentAttemptRepository.findById(id);
        if (attempt == null) {
            throw new PaymentAttemptNotFoundException(
                    "Payment attempt dengan id " + id + " tidak ditemukan"
            );
        }
        return attempt;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PaymentAttempt> findByIdempotencyKey(UUID walletId, String idempotencyKey) {
        requireId(walletId, "Id wallet");
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key wajib diisi");
        }
        return paymentAttemptRepository.findByWalletIdAndIdempotencyKey(
                walletId,
                idempotencyKey.trim()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PaymentAttempt> findSuccessfulByOrderId(UUID orderId) {
        requireId(orderId, "Id order");
        return paymentAttemptRepository.findSuccessfulByOrderId(orderId);
    }

    @Override
    @Transactional
    public PaymentAttempt createPaymentAttempt(PaymentAttempt paymentAttempt) {
        validateAttempt(paymentAttempt);
        paymentAttempt.setIdempotencyKey(paymentAttempt.getIdempotencyKey().trim());

        validateOrderAndWallet(paymentAttempt);

        Optional<PaymentAttempt> existing = paymentAttemptRepository
                .findByWalletIdAndIdempotencyKey(
                        paymentAttempt.getWalletId(),
                        paymentAttempt.getIdempotencyKey()
                );
        if (existing.isPresent()) {
            return resolveExisting(existing.get(), paymentAttempt);
        }

        if (paymentAttempt.getPaymentStatus() == null) {
            paymentAttempt.setPaymentStatus(PaymentStatus.PENDING);
        }
        ensureSingleSuccessRule(paymentAttempt);

        try {
            return paymentAttemptRepository.createPaymentAttempt(paymentAttempt);
        } catch (DuplicateKeyException e) {
            // Bisa jadi request lain dengan kunci idempotensi yang sama menang lebih dulu.
            Optional<PaymentAttempt> raced = paymentAttemptRepository
                    .findByWalletIdAndIdempotencyKey(
                            paymentAttempt.getWalletId(),
                            paymentAttempt.getIdempotencyKey()
                    );
            if (raced.isPresent()) {
                return resolveExisting(raced.get(), paymentAttempt);
            }
            if (paymentAttempt.getPaymentStatus() == PaymentStatus.SUCCESS) {
                throw new IllegalStateException(
                        "Order " + paymentAttempt.getOrderId() + " sudah memiliki pembayaran sukses",
                        e
                );
            }
            throw e;
        }
    }

    @Override
    @Transactional
    public PaymentAttempt updatePaymentAttempt(PaymentAttempt paymentAttempt) {
        if (paymentAttempt == null || paymentAttempt.getId() == null) {
            throw new IllegalArgumentException("Id payment attempt wajib diisi");
        }
        PaymentAttempt existing = getById(paymentAttempt.getId());
        validateAttempt(paymentAttempt);
        paymentAttempt.setIdempotencyKey(paymentAttempt.getIdempotencyKey().trim());

        validateOrderAndWallet(paymentAttempt);

        if (paymentAttempt.getPaymentStatus() == null) {
            paymentAttempt.setPaymentStatus(existing.getPaymentStatus());
        }
        ensureSingleSuccessRule(paymentAttempt);

        try {
            return paymentAttemptRepository.updatePaymentAttempt(paymentAttempt);
        } catch (DuplicateKeyException e) {
            if (paymentAttempt.getPaymentStatus() == PaymentStatus.SUCCESS) {
                throw new IllegalStateException(
                        "Order " + paymentAttempt.getOrderId() + " sudah memiliki pembayaran sukses",
                        e
                );
            }
            throw new IdempotencyConflictException(
                    "Idempotency key sudah digunakan untuk permintaan lain",
                    e
            );
        }
    }

    @Override
    @Transactional
    public PaymentAttempt markAsSucceeded(UUID id) {
        PaymentAttempt attempt = getById(id);
        if (attempt.getPaymentStatus() == PaymentStatus.SUCCESS) {
            return attempt;
        }
        if (attempt.getPaymentStatus() == PaymentStatus.FAILED
                || attempt.getPaymentStatus() == PaymentStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Payment attempt " + id + " tidak dapat diubah menjadi SUCCESS dari status "
                            + attempt.getPaymentStatus()
            );
        }

        ensureSingleSuccessRule(attempt);
        attempt.setPaymentStatus(PaymentStatus.SUCCESS);
        attempt.setFailureReason(null);

        try {
            return paymentAttemptRepository.updatePaymentAttempt(attempt);
        } catch (DuplicateKeyException e) {
            throw new IllegalStateException(
                    "Order " + attempt.getOrderId() + " sudah memiliki pembayaran sukses",
                    e
            );
        }
    }

    @Override
    @Transactional
    public PaymentAttempt markAsFailed(UUID id, String failureReason) {
        PaymentAttempt attempt = getById(id);
        if (attempt.getPaymentStatus() == PaymentStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Payment attempt " + id + " yang sudah SUCCESS tidak dapat diubah menjadi FAILED"
            );
        }
        if (attempt.getPaymentStatus() == PaymentStatus.FAILED) {
            return attempt;
        }

        attempt.setPaymentStatus(PaymentStatus.FAILED);
        attempt.setFailureReason(failureReason);
        return paymentAttemptRepository.updatePaymentAttempt(attempt);
    }

    @Override
    @Transactional
    public void deletePaymentAttempt(UUID id) {
        requireId(id, "Id payment attempt");
        getById(id);

        try {
            paymentAttemptRepository.deletePaymentAttempt(id);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "Payment attempt tidak dapat dihapus karena sudah menghasilkan debit",
                    e
            );
        }
    }

    private PaymentAttempt resolveExisting(
            PaymentAttempt existing,
            PaymentAttempt request
    ) {
        boolean sameOrder = existing.getOrderId().equals(request.getOrderId());
        boolean sameAmount = existing.getAmount().equals(request.getAmount());
        if (!sameOrder || !sameAmount) {
            throw new IdempotencyConflictException(
                    "Idempotency key sudah digunakan untuk permintaan yang berbeda"
            );
        }
        return existing;
    }

    private void validateOrderAndWallet(PaymentAttempt paymentAttempt) {
        Order order = orderRepository.findByOrderId(paymentAttempt.getOrderId());
        if (order == null) {
            throw new OrderNotFoundException(
                    "Order dengan id " + paymentAttempt.getOrderId() + " tidak ditemukan"
            );
        }

        Wallet wallet = walletRepository.findById(paymentAttempt.getWalletId())
                .orElseThrow(() -> new WalletNotFoundException(
                        "Wallet dengan id " + paymentAttempt.getWalletId() + " tidak ditemukan"
                ));

        if (!wallet.getOwner().equals(order.getOrdererId())) {
            throw new IllegalArgumentException(
                    "Wallet " + wallet.getId() + " bukan milik pemesan order " + order.getId()
            );
        }
        if (!paymentAttempt.getAmount().equals(order.getTotalAmount())) {
            throw new IllegalArgumentException(
                    "Nominal pembayaran harus sama dengan total order: " + order.getTotalAmount()
            );
        }
    }

    private void ensureSingleSuccessRule(PaymentAttempt paymentAttempt) {
        if (paymentAttempt.getPaymentStatus() != PaymentStatus.SUCCESS) {
            return;
        }
        Optional<PaymentAttempt> successful = paymentAttemptRepository
                .findSuccessfulByOrderId(paymentAttempt.getOrderId());
        if (successful.isPresent()
                && !successful.get().getId().equals(paymentAttempt.getId())) {
            throw new IllegalStateException(
                    "Order " + paymentAttempt.getOrderId() + " sudah memiliki pembayaran sukses"
            );
        }
    }

    private void validateAttempt(PaymentAttempt paymentAttempt) {
        if (paymentAttempt == null) {
            throw new IllegalArgumentException("Payment attempt wajib diisi");
        }
        if (paymentAttempt.getWalletId() == null) {
            throw new IllegalArgumentException("Id wallet wajib diisi");
        }
        if (paymentAttempt.getOrderId() == null) {
            throw new IllegalArgumentException("Id order wajib diisi");
        }
        if (paymentAttempt.getAmount() == null || paymentAttempt.getAmount() <= 0) {
            throw new IllegalArgumentException("Nominal pembayaran harus lebih dari 0");
        }
        if (paymentAttempt.getIdempotencyKey() == null
                || paymentAttempt.getIdempotencyKey().isBlank()) {
            throw new IllegalArgumentException("Idempotency key wajib diisi");
        }
        if (paymentAttempt.getIdempotencyKey().trim().length() > 255) {
            throw new IllegalArgumentException("Idempotency key maksimal 255 karakter");
        }
    }

    private void requireId(UUID id, String label) {
        if (id == null) {
            throw new IllegalArgumentException(label + " wajib diisi");
        }
    }

}
