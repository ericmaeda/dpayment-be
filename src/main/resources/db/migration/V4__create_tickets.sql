-- Satu unit tiket unik per pesanan dan nomor tiket.
-- Kode tiket juga unik secara global.
CREATE TABLE dpayment.tickets (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id      UUID        NOT NULL
                  REFERENCES dpayment.orders (id) ON DELETE RESTRICT,
    ticket_number INTEGER     NOT NULL CHECK (ticket_number >= 1),
    ticket_code   VARCHAR(100) NOT NULL UNIQUE,
    status        VARCHAR(20) NOT NULL DEFAULT 'ISSUED'
                  CHECK (status IN ('ISSUED', 'USED', 'CANCELLED')),
    issued_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    used_at       TIMESTAMPTZ,
    CONSTRAINT uq_tickets_order_number
        UNIQUE (order_id, ticket_number),
    CONSTRAINT chk_tickets_used_at
        CHECK (used_at IS NULL OR status = 'USED')
);

CREATE INDEX idx_tickets_order_id
    ON dpayment.tickets (order_id);
