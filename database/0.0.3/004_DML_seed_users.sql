INSERT INTO user_account
(username, email, first_name, last_name, password_hash,
 roles, user_type, client_id, is_active, created_by)
VALUES
('internal_admin1', 'internal_admin1@test.com', 'Internal', 'Admin1',
 '$2a$10$abcdefghijklmnopqrstuv', 'ADMIN', 'INTERNAL', NULL, 1, 7),

('client_admin1', 'client_admin1@test.com', 'Client', 'Admin1',
 '$2a$10$abcdefghijklmnopqrstuv', 'ADMIN', 'CLIENT', 1, 1, 7);
