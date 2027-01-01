CREATE TABLE charges (
                         id              UUID         PRIMARY KEY,
                         amount_in_cents BIGINT       NOT NULL CHECK (amount_in_cents > 0),
                         status          VARCHAR(20)  NOT NULL CHECK (status IN ('PENDING', 'PAID', 'FAILED')),
                         customer_name   VARCHAR(120) NOT NULL,
                         description     VARCHAR(255) NOT NULL,
                         created_at      TIMESTAMPTZ  NOT NULL
);