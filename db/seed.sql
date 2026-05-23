-- =====================================================================
-- Customer Management System - Seed data (fallback ~20 rows)
-- Use the POST /api/customers/generate?count=500 endpoint for bulk data.
-- =====================================================================

USE customer_management_db;

INSERT INTO customer (name, email, phone, dob, country, customer_type, preferred_language, status, created_at) VALUES
('Aisha Khan',         'aisha.khan@example.com',         '+971-50-1234567', '1992-04-12', 'United Arab Emirates', 'INDIVIDUAL', 'English',    'ACTIVE',   NOW()),
('Liam OConnor',       'liam.oconnor@example.com',       '+353-87-2345678', '1988-11-03', 'Ireland',              'INDIVIDUAL', 'English',    'ACTIVE',   NOW()),
('Sofia Rossi',        'sofia.rossi@example.com',        '+39-333-4567890', '1995-07-22', 'Italy',                'INDIVIDUAL', 'Italian',    'ACTIVE',   NOW()),
('Hiroshi Tanaka',     'hiroshi.tanaka@example.com',     '+81-90-1234-5678','1980-02-18', 'Japan',                'CORPORATE',  'Japanese',   'ACTIVE',   NOW()),
('Mei Chen',           'mei.chen@example.com',           '+86-138-0013-8000','1990-09-09','China',                'INDIVIDUAL', 'Mandarin',   'ACTIVE',   NOW()),
('Carlos Mendoza',     'carlos.mendoza@example.com',     '+52-55-1234-5678','1985-12-01', 'Mexico',               'INDIVIDUAL', 'Spanish',    'INACTIVE', NOW()),
('Priya Sharma',       'priya.sharma@example.com',       '+91-98-7654-3210','1993-03-30', 'India',                'INDIVIDUAL', 'Hindi',      'ACTIVE',   NOW()),
('Noah Müller',        'noah.muller@example.com',        '+49-151-2345678', '1978-06-14', 'Germany',              'CORPORATE',  'German',     'ACTIVE',   NOW()),
('Isabella Silva',     'isabella.silva@example.com',     '+55-11-91234-5678','1996-08-21','Brazil',               'INDIVIDUAL', 'Portuguese', 'ACTIVE',   NOW()),
('Omar Al-Farsi',      'omar.alfarsi@example.com',       '+968-9123-4567',  '1983-05-05', 'Oman',                 'CORPORATE',  'Arabic',     'ACTIVE',   NOW()),
('Emma Dubois',        'emma.dubois@example.com',        '+33-6-12-34-56-78','1991-10-17','France',               'INDIVIDUAL', 'French',     'INACTIVE', NOW()),
('William Smith',      'william.smith@example.com',      '+1-415-555-0101', '1975-01-25', 'United States',        'CORPORATE',  'English',    'ACTIVE',   NOW()),
('Olivia Johnson',     'olivia.johnson@example.com',     '+1-202-555-0144', '1989-04-09', 'United States',        'INDIVIDUAL', 'English',    'ACTIVE',   NOW()),
('Lucas Andersson',    'lucas.andersson@example.com',    '+46-70-123-4567', '1994-11-11', 'Sweden',               'INDIVIDUAL', 'Swedish',    'ACTIVE',   NOW()),
('Zara Hussein',       'zara.hussein@example.com',       '+974-3312-4567',  '1997-02-28', 'Qatar',                'INDIVIDUAL', 'Arabic',     'ACTIVE',   NOW()),
('Daniel Park',        'daniel.park@example.com',        '+82-10-1234-5678','1986-07-07', 'South Korea',          'CORPORATE',  'Korean',     'ACTIVE',   NOW()),
('Anastasia Ivanova',  'anastasia.ivanova@example.com',  '+7-916-123-4567', '1990-12-19', 'Russia',               'INDIVIDUAL', 'Russian',    'INACTIVE', NOW()),
('Ethan Brown',        'ethan.brown@example.com',        '+44-7700-900123', '1982-03-03', 'United Kingdom',       'CORPORATE',  'English',    'ACTIVE',   NOW()),
('Layla Hassan',       'layla.hassan@example.com',       '+20-100-123-4567','1998-09-15', 'Egypt',                'INDIVIDUAL', 'Arabic',     'ACTIVE',   NOW()),
('Mateo González',     'mateo.gonzalez@example.com',     '+34-612-345-678', '1984-06-26', 'Spain',                'INDIVIDUAL', 'Spanish',    'ACTIVE',   NOW());
