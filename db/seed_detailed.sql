-- =====================================================================
-- Customer Management System - DETAILED model seed data (~15 customers,
-- fully populated across all 6 child tables in a coherent way).
--
-- Coherence guarantees that match the bulk-generator output:
--   * customer_name rows compose the customer_details.full_name
--   * customer_address COUNTRY value equals customer_details.country_of_origin
--   * Both expired and active customer_contact_information rows are present
--   * customer_proof_of_id end_date mixes future / 9999-12-31 / past
-- =====================================================================

USE customer_management_db;

-- -------------------------------------------------------------
-- 1. Aisha Khan — INDIVIDUAL, ACTIVE, UAE
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Aisha Khan', 'FEMALE', '1992-04-12', 'ACTIVE',
        'aisha.khan@example.com', '+971-50-1234567', 'United Arab Emirates', 'Arabic', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Aisha', NOW()),
(@cn, 'LAST_NAME',  'Khan',  NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', '17 Sheikh Zayed Road',     NOW()),
(@cn, 'CITY',       'Dubai',                    NOW()),
(@cn, 'STATE',      'Dubai',                    NOW()),
(@cn, 'COUNTRY',    'United Arab Emirates',     NOW()),
(@cn, 'PINCODE',    '00000',                    NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT', 'P1234567', '2018-01-12', '2028-01-11', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'aisha.khan@example.com', '2020-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+971-50-1234567',        '2020-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW()),
(@cn, 'EXTERNAL', 'EXT-UAE-100001', NOW());

-- -------------------------------------------------------------
-- 2. Rohan Sharma — INDIVIDUAL, ACTIVE, India (AADHAR lifetime)
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Rohan Sharma', 'MALE', '1988-11-03', 'ACTIVE',
        'rohan.sharma@example.com', '+91-98-7654-3210', 'India', 'Hindi', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Rohan',  NOW()),
(@cn, 'LAST_NAME',  'Sharma', NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', '12 MG Road', NOW()),
(@cn, 'CITY',       'Bengaluru',  NOW()),
(@cn, 'STATE',      'Karnataka',  NOW()),
(@cn, 'COUNTRY',    'India',      NOW()),
(@cn, 'PINCODE',    '560001',     NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'AADHAR',           '4321-8765-9012', '2014-06-01', '9999-12-31', NOW()),
(@cn, 'DRIVING_LICENSE',  'DL0123456789',   '2019-03-15', '2029-03-14', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'rohan.sharma@example.com', '2019-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+91-98-7654-3210',         '2019-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW());

-- -------------------------------------------------------------
-- 3. Sofia Müller — CORPORATE, ACTIVE, Germany (expired contact)
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('CORPORATE', 'Sofia Müller', 'FEMALE', '1985-07-22', 'ACTIVE',
        'sofia.muller@example.com', '+49-151-2345678', 'Germany', 'German', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Sofia',  NOW()),
(@cn, 'LAST_NAME',  'Müller', NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', 'Unter den Linden 5', NOW()),
(@cn, 'CITY',       'Berlin',             NOW()),
(@cn, 'STATE',      'Berlin',             NOW()),
(@cn, 'COUNTRY',    'Germany',            NOW()),
(@cn, 'PINCODE',    '10117',              NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT', 'P9876543', '2017-05-10', '2027-05-09', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'sofia.muller.old@example.com', '2017-01-01', '2022-12-31', NOW()),  -- EXPIRED
(@cn, 'EMAIL', 'sofia.muller@example.com',     '2023-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+49-151-2345678',              '2018-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW()),
(@cn, 'EXTERNAL', 'EXT-DEU-200042', NOW());

-- -------------------------------------------------------------
-- 4. Hiroshi Tanaka — INDIVIDUAL, INACTIVE, Japan (expired passport)
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Hiroshi Tanaka', 'MALE', '1955-02-18', 'INACTIVE',
        'hiroshi.tanaka@example.com', '+81-90-1234-5678', 'Japan', 'Japanese', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Hiroshi', NOW()),
(@cn, 'LAST_NAME',  'Tanaka',  NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', '2-1 Chiyoda', NOW()),
(@cn, 'CITY',       'Tokyo',       NOW()),
(@cn, 'COUNTRY',    'Japan',       NOW()),
(@cn, 'PINCODE',    '100-0001',    NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT', 'P5550101', '2010-04-01', '2020-03-31', NOW());  -- EXPIRED

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'hiroshi.tanaka@example.com', '2015-01-01', '2021-01-01', NOW()),  -- EXPIRED
(@cn, 'PHONE', '+81-90-1234-5678',           '2015-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW());

-- -------------------------------------------------------------
-- 5. Priya Iyer — INDIVIDUAL, ACTIVE, India (AADHAR + middle name)
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Priya Anjali Iyer', 'FEMALE', '1994-03-30', 'ACTIVE',
        'priya.iyer@example.com', '+91-99-1234-5678', 'India', 'English', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME',  'Priya',   NOW()),
(@cn, 'MIDDLE_NAME', 'Anjali',  NOW()),
(@cn, 'LAST_NAME',   'Iyer',    NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', '88 Marine Drive', NOW()),
(@cn, 'CITY',       'Mumbai',          NOW()),
(@cn, 'STATE',      'Maharashtra',     NOW()),
(@cn, 'COUNTRY',    'India',           NOW()),
(@cn, 'PINCODE',    '400020',          NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'AADHAR', '1111-2222-3333', '2016-08-15', '9999-12-31', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'priya.iyer@example.com', '2018-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+91-99-1234-5678',       '2018-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW()),
(@cn, 'EXTERNAL', 'EXT-IND-300077', NOW());

-- -------------------------------------------------------------
-- 6. William Smith — CORPORATE, ACTIVE, United States
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('CORPORATE', 'William Smith', 'MALE', '1975-01-25', 'ACTIVE',
        'william.smith@example.com', '+1-415-555-0101', 'United States', 'English', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'William', NOW()),
(@cn, 'LAST_NAME',  'Smith',   NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', '500 Market St',  NOW()),
(@cn, 'CITY',       'San Francisco',  NOW()),
(@cn, 'STATE',      'California',     NOW()),
(@cn, 'COUNTRY',    'United States',  NOW()),
(@cn, 'PINCODE',    '94105',          NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT',         'P2233445', '2019-09-01', '2029-08-31', NOW()),
(@cn, 'DRIVING_LICENSE',  'DL5544332211', '2020-01-15', '2030-01-14', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'william.smith@example.com', '2018-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+1-415-555-0101',           '2018-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW());

-- -------------------------------------------------------------
-- 7. Olivia Johnson — INDIVIDUAL, ACTIVE, United States (expired phone)
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Olivia Johnson', 'FEMALE', '1989-04-09', 'ACTIVE',
        'olivia.johnson@example.com', '+1-202-555-0144', 'United States', 'English', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Olivia',  NOW()),
(@cn, 'LAST_NAME',  'Johnson', NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', '1600 Pennsylvania Ave', NOW()),
(@cn, 'CITY',       'Washington',            NOW()),
(@cn, 'STATE',      'DC',                    NOW()),
(@cn, 'COUNTRY',    'United States',         NOW()),
(@cn, 'PINCODE',    '20500',                 NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT', 'P7788990', '2021-02-01', '2031-01-31', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'olivia.johnson@example.com', '2019-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+1-202-555-9999',            '2017-01-01', '2022-06-30', NOW()),  -- EXPIRED
(@cn, 'PHONE', '+1-202-555-0144',            '2022-07-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW());

-- -------------------------------------------------------------
-- 8. Lucas Andersson — INDIVIDUAL, ACTIVE, Singapore (registered abroad)
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Lucas Andersson', 'MALE', '1994-11-11', 'ACTIVE',
        'lucas.andersson@example.com', '+65-8765-4321', 'Singapore', 'English', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Lucas',     NOW()),
(@cn, 'LAST_NAME',  'Andersson', NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', '1 Raffles Place', NOW()),
(@cn, 'CITY',       'Singapore',       NOW()),
(@cn, 'COUNTRY',    'Singapore',       NOW()),
(@cn, 'PINCODE',    '048616',          NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT', 'P3344556', '2020-06-01', '2030-05-31', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'lucas.andersson@example.com', '2020-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW());

-- -------------------------------------------------------------
-- 9. Isabella Silva — INDIVIDUAL, ACTIVE, Brazil
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Isabella Silva', 'FEMALE', '1996-08-21', 'ACTIVE',
        'isabella.silva@example.com', '+55-11-91234-5678', 'Brazil', 'Portuguese', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Isabella', NOW()),
(@cn, 'LAST_NAME',  'Silva',    NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', 'Av. Paulista 1000', NOW()),
(@cn, 'CITY',       'Sao Paulo',         NOW()),
(@cn, 'STATE',      'Sao Paulo',         NOW()),
(@cn, 'COUNTRY',    'Brazil',            NOW()),
(@cn, 'PINCODE',    '01310-100',         NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT', 'P9988776', '2021-07-15', '2031-07-14', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'isabella.silva@example.com', '2020-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+55-11-91234-5678',          '2020-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW());

-- -------------------------------------------------------------
-- 10. Ethan Brown — CORPORATE, ACTIVE, United Kingdom
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('CORPORATE', 'Ethan Brown', 'MALE', '1982-03-03', 'ACTIVE',
        'ethan.brown@example.com', '+44-7700-900123', 'United Kingdom', 'English', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Ethan', NOW()),
(@cn, 'LAST_NAME',  'Brown', NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', '10 Downing St',   NOW()),
(@cn, 'CITY',       'London',          NOW()),
(@cn, 'STATE',      'Greater London',  NOW()),
(@cn, 'COUNTRY',    'United Kingdom',  NOW()),
(@cn, 'PINCODE',    'SW1A 2AA',        NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT', 'P1122334', '2018-11-01', '2028-10-31', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'ethan.brown@example.com', '2017-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+44-7700-900123',         '2017-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW()),
(@cn, 'EXTERNAL', 'EXT-GBR-500099', NOW());

-- -------------------------------------------------------------
-- 11. Yuki Sato — INDIVIDUAL, ACTIVE, Japan
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Yuki Sato', 'FEMALE', '2001-05-14', 'ACTIVE',
        'yuki.sato@example.com', '+81-80-1111-2222', 'Japan', 'Japanese', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Yuki', NOW()),
(@cn, 'LAST_NAME',  'Sato', NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', '3-5 Shibuya',  NOW()),
(@cn, 'CITY',       'Tokyo',        NOW()),
(@cn, 'COUNTRY',    'Japan',        NOW()),
(@cn, 'PINCODE',    '150-0002',     NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT', 'P9090901', '2022-04-01', '2032-03-31', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'yuki.sato@example.com', '2022-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+81-80-1111-2222',      '2022-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW());

-- -------------------------------------------------------------
-- 12. Omar Al-Farsi — CORPORATE, ACTIVE, UAE (expired DL)
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('CORPORATE', 'Omar Al-Farsi', 'MALE', '1983-05-05', 'ACTIVE',
        'omar.alfarsi@example.com', '+971-50-9876543', 'United Arab Emirates', 'Arabic', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Omar',     NOW()),
(@cn, 'LAST_NAME',  'Al-Farsi', NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', 'Corniche Road',           NOW()),
(@cn, 'CITY',       'Abu Dhabi',               NOW()),
(@cn, 'COUNTRY',    'United Arab Emirates',    NOW()),
(@cn, 'PINCODE',    '00000',                   NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT',         'P4455667', '2015-03-01', '2025-02-28', NOW()),  -- nearly expired
(@cn, 'DRIVING_LICENSE',  'DL9988776655', '2012-06-01', '2022-05-31', NOW());  -- EXPIRED

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'omar.alfarsi@example.com', '2018-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+971-50-9876543',          '2018-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW()),
(@cn, 'EXTERNAL', 'EXT-UAE-600200', NOW());

-- -------------------------------------------------------------
-- 13. Anastasia Ivanova — INDIVIDUAL, INACTIVE, Germany (expired email)
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Anastasia Ivanova', 'FEMALE', '1990-12-19', 'INACTIVE',
        'anastasia.ivanova@example.com', '+49-176-1234567', 'Germany', 'German', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Anastasia', NOW()),
(@cn, 'LAST_NAME',  'Ivanova',   NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', 'Maximilianstrasse 12', NOW()),
(@cn, 'CITY',       'Munich',               NOW()),
(@cn, 'STATE',      'Bavaria',              NOW()),
(@cn, 'COUNTRY',    'Germany',              NOW()),
(@cn, 'PINCODE',    '80539',                NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT', 'P1010202', '2016-08-15', '2026-08-14', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'anastasia.ivanova@example.com', '2016-01-01', '2021-12-31', NOW()),  -- EXPIRED
(@cn, 'PHONE', '+49-176-1234567',               '2016-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW());

-- -------------------------------------------------------------
-- 14. Mateo Gonzalez — INDIVIDUAL, ACTIVE, Brazil (middle name)
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Mateo Luis Gonzalez', 'MALE', '1984-06-26', 'ACTIVE',
        'mateo.gonzalez@example.com', '+55-21-98765-4321', 'Brazil', 'Portuguese', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME',  'Mateo',    NOW()),
(@cn, 'MIDDLE_NAME', 'Luis',     NOW()),
(@cn, 'LAST_NAME',   'Gonzalez', NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', 'Rua Copacabana 200',   NOW()),
(@cn, 'CITY',       'Rio de Janeiro',       NOW()),
(@cn, 'STATE',      'Rio de Janeiro',       NOW()),
(@cn, 'COUNTRY',    'Brazil',               NOW()),
(@cn, 'PINCODE',    '22070-001',            NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT',        'P6677889', '2019-10-01', '2029-09-30', NOW()),
(@cn, 'DRIVING_LICENSE', 'DL1212121212', '2017-04-01', '2027-03-31', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'mateo.gonzalez@example.com', '2019-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+55-21-98765-4321',          '2019-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW()),
(@cn, 'EXTERNAL', 'EXT-BRA-700321', NOW());

-- -------------------------------------------------------------
-- 15. Layla Hassan — INDIVIDUAL, ACTIVE, UAE (Aadhar lifetime + active)
-- -------------------------------------------------------------
INSERT INTO customer_details
    (customer_type, full_name, gender, dob, status, email, mobile_number, country_of_origin, preferred_language, created_at)
VALUES ('INDIVIDUAL', 'Layla Hassan', 'FEMALE', '1998-09-15', 'ACTIVE',
        'layla.hassan@example.com', '+971-55-2233445', 'United Arab Emirates', 'Arabic', NOW());
SET @cn := LAST_INSERT_ID();

INSERT INTO customer_name (customer_number, name_component_type, name_value, created_at) VALUES
(@cn, 'FIRST_NAME', 'Layla',  NOW()),
(@cn, 'LAST_NAME',  'Hassan', NOW());

INSERT INTO customer_address (customer_number, address_component_type, address_value, created_at) VALUES
(@cn, 'FIRST_LINE', 'Jumeirah Beach Road',  NOW()),
(@cn, 'CITY',       'Dubai',                NOW()),
(@cn, 'COUNTRY',    'United Arab Emirates', NOW()),
(@cn, 'PINCODE',    '00000',                NOW());

INSERT INTO customer_proof_of_id (customer_number, proof_type, proof_value, start_date, end_date, created_at) VALUES
(@cn, 'PASSPORT', 'P3030303', '2020-02-10', '2030-02-09', NOW());

INSERT INTO customer_contact_information (customer_number, contact_type, contact_value, start_date, end_date, created_at) VALUES
(@cn, 'EMAIL', 'layla.hassan@example.com', '2020-01-01', '2030-01-01', NOW()),
(@cn, 'PHONE', '+971-55-2233445',          '2020-01-01', '2030-01-01', NOW());

INSERT INTO customer_identification (customer_number, identification_type, identification_item, created_at) VALUES
(@cn, 'INTERNAL', CONCAT('CUST-', LPAD(@cn,8,'0')), NOW());
