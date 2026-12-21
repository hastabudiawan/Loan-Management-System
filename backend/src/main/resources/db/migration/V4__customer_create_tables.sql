CREATE SEQUENCE customer.customer_number_seq START 1;

CREATE TABLE customer.customer (
    id                    uuid          PRIMARY KEY DEFAULT gen_random_uuid(),
    version               bigint        NOT NULL DEFAULT 0,
    created_at            timestamptz   NOT NULL,
    created_by            varchar(100)  NOT NULL,
    updated_at            timestamptz   NOT NULL,
    updated_by            varchar(100)  NOT NULL,
    customer_number       varchar(20)   NOT NULL UNIQUE,
    national_id_encrypted text          NOT NULL,
    national_id_hash      varchar(64)   NOT NULL UNIQUE,
    national_id_last4     varchar(4)    NOT NULL,
    full_name             varchar(200)  NOT NULL,
    birth_place           varchar(100),
    birth_date            date          NOT NULL,
    phone                 varchar(30)   NOT NULL,
    email                 varchar(200),
    address               varchar(500)  NOT NULL,
    city                  varchar(100)  NOT NULL,
    tax_id_encrypted      text,
    tax_id_last4          varchar(4),
    occupation            varchar(100),
    employer_name         varchar(200),
    monthly_income        numeric(19,2),
    branch_code           varchar(20)   NOT NULL,
    kyc_status            varchar(20)   NOT NULL DEFAULT 'PENDING',
    kyc_decided_at        timestamptz,
    kyc_decided_by        varchar(100),
    kyc_note              varchar(500),
    CONSTRAINT ck_customer_kyc_status CHECK (kyc_status IN ('PENDING', 'VERIFIED', 'REJECTED')),
    CONSTRAINT ck_customer_income CHECK (monthly_income IS NULL OR monthly_income >= 0)
);

-- Kode cabang dicek oleh aplikasi (modul Master Data), bukan foreign key lintas modul.
CREATE INDEX ix_customer_branch ON customer.customer (branch_code);