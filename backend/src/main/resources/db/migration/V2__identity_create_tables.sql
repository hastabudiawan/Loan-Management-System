-- Pengguna LMS. Dibuat otomatis saat pertama kali masuk (just-in-time).
CREATE TABLE identity.app_user (
    id               uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    version          bigint       NOT NULL DEFAULT 0,
    created_at       timestamptz  NOT NULL,
    created_by       varchar(100) NOT NULL,
    updated_at       timestamptz  NOT NULL,
    updated_by       varchar(100) NOT NULL,
    keycloak_subject varchar(64)  NOT NULL UNIQUE,
    username         varchar(100) NOT NULL,
    display_name     varchar(200),
    email            varchar(200),
    active           boolean      NOT NULL DEFAULT true,
    all_branches     boolean      NOT NULL DEFAULT false
);

CREATE UNIQUE INDEX ux_app_user_username ON identity.app_user (lower(username));

-- Cabang yang boleh diakses pengguna. Kode cabang divalidasi oleh aplikasi
-- (modul Master Data), bukan oleh foreign key lintas modul.
CREATE TABLE identity.user_branch (
    user_id     uuid        NOT NULL REFERENCES identity.app_user (id) ON DELETE CASCADE,
    branch_code varchar(20) NOT NULL,
    PRIMARY KEY (user_id, branch_code)
);

-- Jejak aktivitas. Hanya-tambah: tidak ada update, delete, atau truncate.
CREATE TABLE identity.audit_log (
    id             uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    occurred_at    timestamptz  NOT NULL,
    actor          varchar(100) NOT NULL,
    action         varchar(100) NOT NULL,
    entity_type    varchar(100),
    entity_id      varchar(100),
    correlation_id varchar(64),
    details        text
);

CREATE INDEX ix_audit_log_occurred_at ON identity.audit_log (occurred_at DESC);
CREATE INDEX ix_audit_log_entity ON identity.audit_log (entity_type, entity_id);

CREATE FUNCTION identity.prevent_audit_log_change() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'audit_log bersifat hanya-tambah: operasi % tidak diizinkan', TG_OP;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_audit_log_no_update_delete
    BEFORE UPDATE OR DELETE ON identity.audit_log
    FOR EACH ROW EXECUTE FUNCTION identity.prevent_audit_log_change();

CREATE TRIGGER trg_audit_log_no_truncate
    BEFORE TRUNCATE ON identity.audit_log
    FOR EACH STATEMENT EXECUTE FUNCTION identity.prevent_audit_log_change();