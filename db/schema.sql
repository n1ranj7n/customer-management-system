-- =====================================================================
-- Customer Management System - Schema
-- =====================================================================

CREATE DATABASE IF NOT EXISTS customer_management_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE customer_management_db;

-- ---------------------------------------------------------------------
-- Core customer table (matches JPA entity in com.mit.cms.entity.Customer)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer (
    id                  BIGINT          NOT NULL AUTO_INCREMENT,
    name                VARCHAR(60)     NOT NULL,
    email               VARCHAR(120)    NOT NULL,
    phone               VARCHAR(30)     DEFAULT NULL,
    dob                 DATE            DEFAULT NULL,
    country             VARCHAR(60)     DEFAULT NULL,
    customer_type       VARCHAR(20)     DEFAULT NULL,
    preferred_language  VARCHAR(40)     DEFAULT NULL,
    status              VARCHAR(20)     DEFAULT 'ACTIVE',
    created_at          DATETIME        DEFAULT NULL,

    -- ----------------------------------------------------------------
    -- Optional fintech-lab audit columns (uncomment to enable).
    -- These align with the lab's standard audit-field convention.
    -- ----------------------------------------------------------------
    -- user_id          VARCHAR(64)     DEFAULT NULL,
    -- ws_id            VARCHAR(64)     DEFAULT NULL,
    -- host_ts          DATETIME        DEFAULT NULL,
    -- local_ts         DATETIME        DEFAULT NULL,
    -- uuid             CHAR(36)        DEFAULT NULL,

    PRIMARY KEY (id),
    UNIQUE KEY uk_customer_email (email),
    KEY idx_customer_country (country),
    KEY idx_customer_status (status),
    KEY idx_customer_type (customer_type),
    KEY idx_customer_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
