-- attempt_seq adalah identitas internal BIGINT.
-- Mode GENERATED ALWAYS AS IDENTITY dipilih agar nomor urut tidak dapat
-- ditimpa aplikasi; lompatan nomor setelah rollback adalah normal dan
-- bukan bukti data hilang.
CREATE TABLE dpayment.payment_attempts (
    attempt_seq     BIGINT GENERATED ALWAYS AS IDENTITY UNIQUE,
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    wallet_id       UUID         NOT NULL
                    REFERENCES dpayment.wallets (id) ON DELETE RESTRICT,
    order_id        UUID         NOT NULL
                    REFERENCES dpayment.orders (id) ON DELETE RESTRICT,
    amount          BIGINT       NOT NULL CHECK (amount > 0),
    idempotency_key VARCHAR(255) NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
                    CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED', 'CANCELLED')),
    failure_reason  TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_payment_attempts_wallet_idempotency
        UNIQUE (wallet_id, idempotency_key)
);

-- Mencegah dua percobaan SUCCESS untuk pesanan yang sama walaupun
-- keduanya memakai kunci idempotensi berbeda.
CREATE UNIQUE INDEX uq_payment_attempts_success_order
    ON dpayment.payment_attempts (order_id)
    WHERE status = 'SUCCESS';

CREATE INDEX idx_payment_attempts_order_id
    ON dpayment.payment_attempts (order_id);

CREATE INDEX idx_payment_attempts_wallet_created
    ON dpayment.payment_attempts (wallet_id, created_at DESC, attempt_seq DESC);

-- Satu percobaan pembayaran menghasilkan nol atau satu debit.
-- order_id didenormalisasi agar debit kedua untuk pesanan yang sama
-- ditolak langsung oleh constraint UNIQUE.
CREATE TABLE dpayment.debits (
    debit_seq      BIGINT GENERATED ALWAYS AS IDENTITY UNIQUE,
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id     UUID        NOT NULL UNIQUE
                   REFERENCES dpayment.payment_attempts (id) ON DELETE RESTRICT,
    order_id       UUID        NOT NULL UNIQUE
                   REFERENCES dpayment.orders (id) ON DELETE RESTRICT,
    amount         BIGINT      NOT NULL CHECK (amount > 0),
    balance_before BIGINT      NOT NULL CHECK (balance_before >= 0),
    balance_after  BIGINT      NOT NULL CHECK (balance_after >= 0),
    created_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_debits_balance_change
        CHECK (balance_after = balance_before - amount)
);
