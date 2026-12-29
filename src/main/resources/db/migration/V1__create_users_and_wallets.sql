-- Identitas pengguna dan dompet memakai UUID.
-- Email dan username unik tanpa membedakan kapitalisasi.
CREATE TABLE dpayment.users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username        VARCHAR(50)  NOT NULL,
    hashed_password TEXT         NOT NULL,
    email           VARCHAR(255) NOT NULL,
    phone_number    VARCHAR(30),
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE', 'SUSPENDED', 'DEACTIVATED')),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uq_users_username_lower
    ON dpayment.users (lower(username));

CREATE UNIQUE INDEX uq_users_email_lower
    ON dpayment.users (lower(email));

-- Satu pengguna paling banyak memiliki satu dompet.
-- Saldo boleh nol, tetapi tidak boleh negatif.
CREATE TABLE dpayment.wallets (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner       UUID        NOT NULL UNIQUE
                REFERENCES dpayment.users (id) ON DELETE RESTRICT,
    balance     BIGINT      NOT NULL DEFAULT 0
                CHECK (balance >= 0),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
