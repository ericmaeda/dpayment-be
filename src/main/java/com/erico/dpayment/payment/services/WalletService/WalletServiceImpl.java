package com.erico.dpayment.payment.services.WalletService;

import com.erico.dpayment.payment.exceptions.DuplicateWalletException;
import com.erico.dpayment.payment.exceptions.InsufficientBalanceException;
import com.erico.dpayment.payment.exceptions.UserNotFoundException;
import com.erico.dpayment.payment.exceptions.WalletNotFoundException;
import com.erico.dpayment.payment.models.Wallet;
import com.erico.dpayment.payment.repositories.UserRepository.UserRepository;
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
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Wallet> findAll() {
        return walletRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Wallet> findById(UUID id) {
        requireId(id);
        return walletRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Wallet> findByOwner(UUID ownerId) {
        requireId(ownerId);
        return walletRepository.findByOwner(ownerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Wallet getById(UUID id) {
        requireId(id);
        return walletRepository.findById(id)
                .orElseThrow(() -> new WalletNotFoundException("Wallet dengan id " + id + " tidak ditemukan"));
    }

    @Override
    @Transactional(readOnly = true)
    public Wallet getByOwner(UUID ownerId) {
        requireId(ownerId);
        return walletRepository.findByOwner(ownerId)
                .orElseThrow(() -> new WalletNotFoundException(
                        "Wallet untuk user " + ownerId + " tidak ditemukan"
                ));
    }

    @Override
    @Transactional
    public Wallet addWallet(Wallet wallet) {
        if (wallet == null) {
            throw new IllegalArgumentException("Wallet wajib diisi");
        }
        if (wallet.getOwner() == null) {
            throw new IllegalArgumentException("Pemilik wallet wajib diisi");
        }
        if (wallet.getBalance() != null && wallet.getBalance() < 0) {
            throw new IllegalArgumentException("Saldo wallet tidak boleh negatif");
        }

        UUID ownerId = wallet.getOwner();
        if (userRepository.findById(ownerId).isEmpty()) {
            throw new UserNotFoundException("User dengan id " + ownerId + " tidak ditemukan");
        }
        if (walletRepository.findByOwner(ownerId).isPresent()) {
            throw new DuplicateWalletException("User " + ownerId + " sudah memiliki wallet");
        }

        if (wallet.getBalance() == null) {
            wallet.setBalance(0L);
        }

        try {
            return walletRepository.addWallet(wallet);
        } catch (DuplicateKeyException e) {
            throw new DuplicateWalletException("User " + ownerId + " sudah memiliki wallet", e);
        }
    }

    @Override
    @Transactional
    public Wallet updateBalance(UUID id, Long balance) {
        requireId(id);
        if (balance == null || balance < 0) {
            throw new IllegalArgumentException("Saldo wallet tidak boleh negatif");
        }

        getById(id);
        int updated = walletRepository.updateBalance(id, balance);
        if (updated == 0) {
            throw new WalletNotFoundException("Wallet dengan id " + id + " tidak ditemukan");
        }
        return getById(id);
    }

    @Override
    @Transactional
    public boolean tryDebit(UUID id, Long amount) {
        requireId(id);
        validateAmount(amount);

        int updated = walletRepository.debitIfSufficient(id, amount);
        if (updated > 0) {
            return true;
        }

        // Bedakan antara wallet tidak ada dan saldo kurang.
        if (walletRepository.findById(id).isEmpty()) {
            throw new WalletNotFoundException("Wallet dengan id " + id + " tidak ditemukan");
        }
        return false;
    }

    @Override
    @Transactional
    public Wallet debit(UUID id, Long amount) {
        requireId(id);
        validateAmount(amount);

        int updated = walletRepository.debitIfSufficient(id, amount);
        if (updated == 0) {
            Wallet wallet = walletRepository.findById(id)
                    .orElseThrow(() -> new WalletNotFoundException(
                            "Wallet dengan id " + id + " tidak ditemukan"
                    ));
            throw new InsufficientBalanceException(
                    "Saldo tidak cukup. Saldo saat ini: " + wallet.getBalance()
                            + ", diperlukan: " + amount
            );
        }
        return getById(id);
    }

    @Override
    @Transactional
    public void deleteWallet(UUID id) {
        requireId(id);
        getById(id);

        try {
            int deleted = walletRepository.deleteWallet(id);
            if (deleted == 0) {
                throw new WalletNotFoundException("Wallet dengan id " + id + " tidak ditemukan");
            }
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "Wallet tidak dapat dihapus karena masih memiliki riwayat pembayaran",
                    e
            );
        }
    }

    private void requireId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Id wallet wajib diisi");
        }
    }

    private void validateAmount(Long amount) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Nominal harus lebih dari 0");
        }
    }

}
