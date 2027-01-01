package com.erico.dpayment.payment.repositories.WalletRepository;

import com.erico.dpayment.payment.mappers.WalletMapper;
import com.erico.dpayment.payment.models.Wallet;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class WalletRepositoryImpl implements WalletRepository {

    private final JdbcTemplate jdbcTemplate;
    private final WalletMapper walletMapper = new WalletMapper();

    @Override
    public List<Wallet> findAll() {
        String sql =
                """
                    SELECT * FROM dpayment.wallets
                    ORDER BY created_at, id
                """;

        return jdbcTemplate.query(sql, walletMapper);
    }

    @Override
    public Optional<Wallet> findById(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.wallets WHERE id = ?
                """;

        return jdbcTemplate.query(sql, walletMapper, id)
                .stream()
                .findFirst();
    }

    @Override
    public Optional<Wallet> findByOwner(UUID ownerId) {
        String sql =
                """
                    SELECT * FROM dpayment.wallets WHERE owner = ?
                """;

        return jdbcTemplate.query(sql, walletMapper, ownerId)
                .stream()
                .findFirst();
    }

    @Override
    public Optional<Wallet> findByIdForUpdate(UUID id) {
        String sql =
                """
                    SELECT * FROM dpayment.wallets WHERE id = ? FOR UPDATE
                """;

        return jdbcTemplate.query(sql, walletMapper, id)
                .stream()
                .findFirst();
    }

    @Override
    public Wallet addWallet(Wallet wallet) {
        String sql =
                """
                    INSERT INTO dpayment.wallets (id, owner, balance)
                    VALUES (COALESCE(?::uuid, gen_random_uuid()), ?, ?)
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                walletMapper,
                wallet.getId(),
                wallet.getOwner(),
                wallet.getBalance() != null ? wallet.getBalance() : 0L
        );
    }

    @Override
    public Wallet updateBalance(UUID id, Long balance) {
        String sql =
                """
                    UPDATE dpayment.wallets
                    SET balance = ?, updated_at = CURRENT_TIMESTAMP
                    WHERE id = ?
                    RETURNING *
                """;

        return jdbcTemplate.queryForObject(sql, walletMapper, balance, id);
    }

    @Override
    public int debitIfSufficient(UUID id, Long amount) {
        String sql =
                """
                    UPDATE dpayment.wallets
                    SET balance = balance - ?, updated_at = CURRENT_TIMESTAMP
                    WHERE id = ? AND balance >= ?
                """;

        return jdbcTemplate.update(sql, amount, id, amount);
    }

    @Override
    public int deleteWallet(UUID id) {
        String sql =
                """
                    DELETE FROM dpayment.wallets WHERE id = ?
                """;

        return jdbcTemplate.update(sql, id);
    }

}
