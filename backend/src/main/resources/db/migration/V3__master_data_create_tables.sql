CREATE TABLE master_data.branch (
    id         uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    version    bigint       NOT NULL DEFAULT 0,
    created_at timestamptz  NOT NULL,
    created_by varchar(100) NOT NULL,
    updated_at timestamptz  NOT NULL,
    updated_by varchar(100) NOT NULL,
    code       varchar(20)  NOT NULL UNIQUE,
    name       varchar(200) NOT NULL,
    address    varchar(500),
    city       varchar(100),
    active     boolean      NOT NULL DEFAULT true,
    CONSTRAINT ck_branch_code CHECK (code ~ '^[A-Z0-9_-]{2,20}$')
);

CREATE TABLE master_data.product (
    id                   uuid          PRIMARY KEY DEFAULT gen_random_uuid(),
    version              bigint        NOT NULL DEFAULT 0,
    created_at           timestamptz   NOT NULL,
    created_by           varchar(100)  NOT NULL,
    updated_at           timestamptz   NOT NULL,
    updated_by           varchar(100)  NOT NULL,
    code                 varchar(30)   NOT NULL UNIQUE,
    name                 varchar(200)  NOT NULL,
    description          varchar(1000),
    interest_method      varchar(30)   NOT NULL,
    annual_interest_rate numeric(9,6)  NOT NULL,
    min_amount           numeric(19,2) NOT NULL,
    max_amount           numeric(19,2) NOT NULL,
    min_tenor_months     int           NOT NULL,
    max_tenor_months     int           NOT NULL,
    admin_fee_percent    numeric(9,6)  NOT NULL DEFAULT 0,
    fixed_fee            numeric(19,2) NOT NULL DEFAULT 0,
    penalty_rate_per_day numeric(9,6)  NOT NULL DEFAULT 0,
    grace_days           int           NOT NULL DEFAULT 0,
    collateral_required  boolean       NOT NULL DEFAULT false,
    active               boolean       NOT NULL DEFAULT true,
    CONSTRAINT ck_product_code CHECK (code ~ '^[A-Z0-9_-]{2,30}$'),
    CONSTRAINT ck_product_method CHECK (interest_method IN ('FLAT', 'ANNUITY', 'DECLINING_BALANCE')),
    CONSTRAINT ck_product_amount CHECK (min_amount > 0 AND max_amount >= min_amount),
    CONSTRAINT ck_product_tenor CHECK (min_tenor_months > 0 AND max_tenor_months >= min_tenor_months),
    CONSTRAINT ck_product_rates CHECK (
        annual_interest_rate BETWEEN 0 AND 100
        AND admin_fee_percent BETWEEN 0 AND 100
        AND penalty_rate_per_day BETWEEN 0 AND 100),
    CONSTRAINT ck_product_fee CHECK (fixed_fee >= 0),
    CONSTRAINT ck_product_grace CHECK (grace_days >= 0)
);