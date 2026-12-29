package com.erico.dpayment.payment.services.WalletService;

import com.erico.dpayment.payment.models.Wallet;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WalletService {

    List<Wallet> findAll();

    Optional<Wallet> findById(UUID id);

    Optional<Wallet> findByOwner(UUID ownerId);

    Wallet getById(UUID id);

    Wallet getByOwner(UUID ownerId);

    Wallet addWallet(Wallet wallet);

    Wallet updateBalance(UUID id, Long balance);

    /**
     * Mengurangi saldo secara atomik. Mengembalikan false bila saldo tidak cukup.
     *
     * @throws WalletNotFoundException bila dompet tidak ditemukan
     */
    boolean tryDebit(UUID id, Long amount);

    /**
     * Mengurangi saldo secara atomik atau melempar InsufficientBalanceException.
     */
    Wallet debit(UUID id, Long amount);

    void deleteWallet(UUID id);

}
