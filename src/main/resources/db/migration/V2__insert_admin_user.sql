-- Create initial administrator user
INSERT INTO users (
    username,
    email,
    password_hash,
    role,
    first_name,
    last_name,
    enabled
)
VALUES (
           'admin',
           'admin@example.com',
           '$2a$12$IVW6d.lsmK/38S6PJhWJxufDx/bb4gIvMaE/H3lP2bhV3yJ0oSawy',
           'ADMIN',
           'System',
           'Administrator',
           TRUE
       );