-- Konser tidak memiliki nomor kursi; kuota hanya berupa jumlah tiket.
CREATE TABLE dpayment.concerts (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    concert_name         VARCHAR(150) NOT NULL,
    concert_description  TEXT,
    concert_venue        VARCHAR(255) NOT NULL,
    concert_date         TIMESTAMPTZ  NOT NULL,
    ticket_price         BIGINT       NOT NULL CHECK (ticket_price > 0),
    total_quota          INTEGER      NOT NULL CHECK (total_quota >= 0),
    available_quota      INTEGER      NOT NULL CHECK (available_quota >= 0),
    status               VARCHAR(20)  NOT NULL DEFAULT 'UPCOMING'
                         CHECK (status IN ('UPCOMING', 'ON_SALE', 'CLOSED', 'CANCELLED', 'COMPLETED')),
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_concerts_available_quota
        CHECK (available_quota <= total_quota)
);

-- Harga satuan disalin saat pemesanan agar perubahan harga konser tidak
-- mengubah tagihan lama. Jumlah tiket per pesanan dibatasi 1..3.
CREATE TABLE dpayment.orders (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    orderer_id   UUID        NOT NULL
                 REFERENCES dpayment.users (id) ON DELETE RESTRICT,
    concert_id   UUID        NOT NULL
                 REFERENCES dpayment.concerts (id) ON DELETE RESTRICT,
    quantity     INTEGER     NOT NULL CHECK (quantity BETWEEN 1 AND 3),
    unit_price   BIGINT      NOT NULL CHECK (unit_price > 0),
    total_amount BIGINT      NOT NULL CHECK (total_amount > 0),
    status       VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                 CHECK (status IN ('PENDING', 'PAID', 'CANCELLED')),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_orders_total_amount
        CHECK (total_amount = unit_price * quantity)
);

CREATE INDEX idx_orders_orderer_id
    ON dpayment.orders (orderer_id);

CREATE INDEX idx_orders_concert_id
    ON dpayment.orders (concert_id);
