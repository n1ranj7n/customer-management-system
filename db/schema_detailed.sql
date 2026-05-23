-- =====================================================================
-- Customer Management System - DETAILED multi-table model
-- (Separate from the flat `customer` table in schema.sql — both coexist.)
--
-- Audit-column deviation from the lab's OFSAA sample:
--   * Each table carries a single `created_at` only.
--   * host_ts / ws_id / uuid / acpt_ts are intentionally NOT modelled.
--   * Rows are updated/deleted in place — there is no insert-only history
--     and no versioning column.
-- =====================================================================

USE customer_management_db;

-- ---------------------------------------------------------------------
-- Lookup / master classifications (CUSTOMER_TYPE, ID_TYPE, GENDER, etc.)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer_classification (
    classification_id    BIGINT       NOT NULL AUTO_INCREMENT,
    classification_type  VARCHAR(50)  NOT NULL,
    classification_value VARCHAR(80)  NOT NULL,
    effective_date       DATE         DEFAULT NULL,
    created_at           DATETIME     DEFAULT NULL,
    PRIMARY KEY (classification_id),
    KEY idx_cc_type (classification_type),
    KEY idx_cc_type_value (classification_type, classification_value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Core customer record (parent of all child tables below)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer_details (
    customer_number     BIGINT       NOT NULL AUTO_INCREMENT,
    customer_type       VARCHAR(50)  DEFAULT NULL,
    full_name           VARCHAR(60)  NOT NULL,
    gender              VARCHAR(20)  DEFAULT NULL,
    dob                 DATE         DEFAULT NULL,
    status              VARCHAR(20)  DEFAULT 'ACTIVE',
    email               VARCHAR(120) DEFAULT NULL,
    mobile_number       VARCHAR(30)  DEFAULT NULL,
    country_of_origin   VARCHAR(60)  DEFAULT NULL,
    preferred_language  VARCHAR(40)  DEFAULT NULL,
    created_at          DATETIME     DEFAULT NULL,
    PRIMARY KEY (customer_number),
    KEY idx_cd_type    (customer_type),
    KEY idx_cd_status  (status),
    KEY idx_cd_country (country_of_origin),
    KEY idx_cd_name    (full_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Name components (FIRST_NAME / MIDDLE_NAME / LAST_NAME ...)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer_name (
    id                    BIGINT      NOT NULL AUTO_INCREMENT,
    customer_number       BIGINT      NOT NULL,
    name_component_type   VARCHAR(30) NOT NULL,
    name_value            VARCHAR(80) NOT NULL,
    created_at            DATETIME    DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_cn_customer  (customer_number),
    KEY idx_cn_component (name_component_type),
    CONSTRAINT fk_cn_customer FOREIGN KEY (customer_number)
        REFERENCES customer_details (customer_number)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Identifications (internal / external customer IDs)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer_identification (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    customer_number      BIGINT       NOT NULL,
    identification_type  VARCHAR(30)  NOT NULL,
    identification_item  VARCHAR(120) NOT NULL,
    created_at           DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_ci_customer (customer_number),
    KEY idx_ci_type     (identification_type),
    CONSTRAINT fk_ci_customer FOREIGN KEY (customer_number)
        REFERENCES customer_details (customer_number)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Proof of identification (AADHAR / PASSPORT / DRIVING_LICENSE ...)
-- end_date = 9999-12-31 means "lifetime / no expiry".
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer_proof_of_id (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    customer_number BIGINT       NOT NULL,
    proof_type      VARCHAR(30)  NOT NULL,
    proof_value     VARCHAR(120) NOT NULL,
    start_date      DATE         DEFAULT NULL,
    end_date        DATE         DEFAULT NULL,
    created_at      DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_cp_customer (customer_number),
    KEY idx_cp_type     (proof_type),
    CONSTRAINT fk_cp_customer FOREIGN KEY (customer_number)
        REFERENCES customer_details (customer_number)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Contact information (EMAIL / PHONE ...) with validity window
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer_contact_information (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    customer_number BIGINT       NOT NULL,
    contact_type    VARCHAR(20)  NOT NULL,
    contact_value   VARCHAR(120) NOT NULL,
    start_date      DATE         DEFAULT NULL,
    end_date        DATE         DEFAULT NULL,
    created_at      DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_cci_customer (customer_number),
    KEY idx_cci_type     (contact_type),
    CONSTRAINT fk_cci_customer FOREIGN KEY (customer_number)
        REFERENCES customer_details (customer_number)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Address components (FIRST_LINE / CITY / STATE / COUNTRY / PINCODE ...)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer_address (
    id                       BIGINT       NOT NULL AUTO_INCREMENT,
    customer_number          BIGINT       NOT NULL,
    address_component_type   VARCHAR(30)  NOT NULL,
    address_value            VARCHAR(200) NOT NULL,
    created_at               DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_ca_customer  (customer_number),
    KEY idx_ca_component (address_component_type),
    CONSTRAINT fk_ca_customer FOREIGN KEY (customer_number)
        REFERENCES customer_details (customer_number)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================================
-- Seed: classification lookup rows
-- =====================================================================
INSERT INTO customer_classification (classification_type, classification_value, effective_date, created_at) VALUES
('CUSTOMER_TYPE', 'INDIVIDUAL',     CURDATE(), NOW()),
('CUSTOMER_TYPE', 'CORPORATE',      CURDATE(), NOW()),
('CUSTOMER_TYPE', 'GOVERNMENT',     CURDATE(), NOW()),

('GENDER',        'MALE',           CURDATE(), NOW()),
('GENDER',        'FEMALE',         CURDATE(), NOW()),
('GENDER',        'OTHER',          CURDATE(), NOW()),

('ID_TYPE',       'AADHAR',         CURDATE(), NOW()),
('ID_TYPE',       'PASSPORT',       CURDATE(), NOW()),
('ID_TYPE',       'DRIVING_LICENSE',CURDATE(), NOW()),
('ID_TYPE',       'PAN',            CURDATE(), NOW()),
('ID_TYPE',       'SSN',            CURDATE(), NOW()),

('ADDRESS_TYPE',  'FIRST_LINE',     CURDATE(), NOW()),
('ADDRESS_TYPE',  'CITY',           CURDATE(), NOW()),
('ADDRESS_TYPE',  'STATE',          CURDATE(), NOW()),
('ADDRESS_TYPE',  'COUNTRY',        CURDATE(), NOW()),
('ADDRESS_TYPE',  'PINCODE',        CURDATE(), NOW()),

('NAME_TYPE',     'FIRST_NAME',     CURDATE(), NOW()),
('NAME_TYPE',     'MIDDLE_NAME',    CURDATE(), NOW()),
('NAME_TYPE',     'LAST_NAME',      CURDATE(), NOW()),

('CONTACT_TYPE',  'EMAIL',          CURDATE(), NOW()),
('CONTACT_TYPE',  'PHONE',          CURDATE(), NOW()),
('CONTACT_TYPE',  'MOBILE',         CURDATE(), NOW()),

('STATUS',        'ACTIVE',         CURDATE(), NOW()),
('STATUS',        'INACTIVE',       CURDATE(), NOW());
