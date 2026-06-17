-- Roles
INSERT INTO roles (name) VALUES
    ('ROLE_ADMIN'), ('ROLE_MANAGER'), ('ROLE_TECHNICIAN'), ('ROLE_CUSTOMER')
ON CONFLICT (name) DO NOTHING;

-- Service types
INSERT INTO service_types (name, description, estimated_duration_minutes, base_price) VALUES
    ('Oil Change',          'Standard engine oil and filter replacement',               30,  49.99),
    ('Tire Rotation',       'Rotate all four tires for even wear',                      45,  29.99),
    ('Brake Inspection',    'Full inspection of brake pads, rotors, and calipers',     60,  59.99),
    ('Brake Pad Replacement','Replace front and/or rear brake pads',                   120, 149.99),
    ('Engine Tune-Up',      'Spark plugs, air filter, and fuel system service',        90,  199.99),
    ('AC Service',          'Air conditioning recharge and leak check',                60,  99.99),
    ('Battery Replacement', 'Test and replace vehicle battery',                        30,  89.99),
    ('Wheel Alignment',     'Four-wheel computerised alignment',                        60,  79.99),
    ('Full Service',        'Comprehensive inspection covering all major systems',     180, 299.99),
    ('Transmission Service','Fluid change and filter replacement',                     90,  179.99)
ON CONFLICT (name) DO NOTHING;

-- Admin user  password: Admin@123  (bcrypt)
INSERT INTO users (first_name, last_name, email, password, phone, enabled) VALUES
    ('System', 'Admin', 'admin@vsms.com',
     '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '+1-555-000-0001', true)
ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'admin@vsms.com' AND r.name = 'ROLE_ADMIN'
ON CONFLICT DO NOTHING;

-- Manager user
INSERT INTO users (first_name, last_name, email, password, phone, enabled) VALUES
    ('Sarah', 'Manager', 'manager@vsms.com',
     '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '+1-555-000-0002', true)
ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'manager@vsms.com' AND r.name = 'ROLE_MANAGER'
ON CONFLICT DO NOTHING;

-- Technician users
INSERT INTO users (first_name, last_name, email, password, phone, enabled) VALUES
    ('Mike',  'Johnson',  'tech1@vsms.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '+1-555-000-0003', true),
    ('Emily', 'Rodriguez','tech2@vsms.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '+1-555-000-0004', true)
ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email IN ('tech1@vsms.com','tech2@vsms.com') AND r.name = 'ROLE_TECHNICIAN'
ON CONFLICT DO NOTHING;

INSERT INTO technicians (user_id, specializations, available)
SELECT u.id, 'Engine, Transmission, Brakes', true FROM users u WHERE u.email = 'tech1@vsms.com'
ON CONFLICT DO NOTHING;

INSERT INTO technicians (user_id, specializations, available)
SELECT u.id, 'AC, Electrical, Diagnostics', true FROM users u WHERE u.email = 'tech2@vsms.com'
ON CONFLICT DO NOTHING;

-- Sample customers
INSERT INTO customers (first_name, last_name, email, phone, address) VALUES
    ('John',  'Smith',   'john.smith@example.com',   '+1-555-100-1001', '123 Main St, Springfield, IL 62701'),
    ('Alice', 'Johnson', 'alice.j@example.com',      '+1-555-100-1002', '456 Oak Ave, Chicago, IL 60601'),
    ('Bob',   'Williams','bob.w@example.com',         '+1-555-100-1003', '789 Pine Rd, Rockford, IL 61101')
ON CONFLICT (email) DO NOTHING;

-- Sample vehicles
INSERT INTO vehicles (customer_id, make, model, year, vin, license_plate, color, mileage)
SELECT c.id, 'Toyota', 'Camry', 2020, '1HGBH41JXMN109186', 'ABC-1234', 'Silver', 35000
FROM customers c WHERE c.email = 'john.smith@example.com'
ON CONFLICT (vin) DO NOTHING;

INSERT INTO vehicles (customer_id, make, model, year, vin, license_plate, color, mileage)
SELECT c.id, 'Honda', 'Civic', 2019, '2T1BURHE0JC034325', 'XYZ-5678', 'Blue', 52000
FROM customers c WHERE c.email = 'alice.j@example.com'
ON CONFLICT (vin) DO NOTHING;

INSERT INTO vehicles (customer_id, make, model, year, vin, license_plate, color, mileage)
SELECT c.id, 'Ford', 'F-150', 2021, '1FTEW1E53MFA12345', 'DEF-9012', 'Black', 28000
FROM customers c WHERE c.email = 'bob.w@example.com'
ON CONFLICT (vin) DO NOTHING;
