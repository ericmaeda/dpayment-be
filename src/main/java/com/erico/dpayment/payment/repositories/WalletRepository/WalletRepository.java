package com.erico.dpayment.payment.repositories.WalletRepository;

import com.erico.dpayment.payment.models.Wallet;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WalletRepository {

    List<Wallet> findAll();

    Optional<Wallet> findById(UUID id);

    Optional<Wallet> findByOwner(UUID ownerId);

    Optional<Wallet> findByIdForUpdate(UUID id);

    Wallet addWallet(Wallet wallet);

    Wallet updateBalance(UUID id, Long balance);

    /**
     * Mengurangi saldo secara atomik hanya jika saldo mencukupi.
     *
     * @return jumlah baris yang berubah (1 bila berhasil, 0 bila saldo kurang)
     */
    int debitIfSufficient(UUID id, Long amount);

    int deleteWallet(UUID id);

}
