-- current sample data is just synthetically generated (I got AI to give me sample date) to validate my current design
--will later encorporate the online datasets I want to use, and use much more substantial data

INSERT INTO users (user_name, email) VALUES
    ('Maya Lin', 'maya@example.com'),
    ('Jordan Patel', 'jordan@example.com');

INSERT INTO brands (brand_name, cruelty_free) VALUES
    ('GlowLab', true),
    ('VelvetForm', false);

INSERT INTO categories (category_name) VALUES
    ('skincare'),
    ('makeup');

INSERT INTO skin_concerns (concern_name, description) VALUES
    ('acne', 'Breakouts, clogged pores, and blemishes'),
    ('dryness', 'Flaky, tight, or dehydrated skin');

INSERT INTO ingredients (ingredient_name) VALUES
    ('Niacinamide'),
    ('Salicylic Acid'),
    ('Hyaluronic Acid'),
    ('Dimethicone');

INSERT INTO products (product_name, price, brand_id, category_id) VALUES
    ('Gentle Gel Cleanser', 18.00, 1, 1),
    ('Hydrating Serum', 24.50, 1, 1),
    ('Blemish Spot Treatment', 15.00, 1, 1),
    ('Satin Matte Foundation', 32.00, 2, 2);

INSERT INTO routines (routine_name, user_id, routine_time) VALUES
    ('Morning Glow', 1, 'AM'),
    ('Evening Reset', 1, 'PM'),
    ('Quick Daytime', 2, 'AM');


INSERT INTO user_skin_concerns (user_id, concern_id) VALUES
    (1, 1),
    (1, 2),
    (2, 1);

INSERT INTO user_products (user_id, product_id, quantity, purchase_date, expiration_date) VALUES
    (1, 1, 1, '2026-09-01', '2027-09-01'),
    (1, 2, 2, '2026-09-10', '2027-06-10'),
    (1, 4, 1, '2026-08-15', '2027-08-15'),
    (2, 1, 1, '2026-10-01', '2027-10-01');

INSERT INTO product_ingredients (product_id, ingredient_id) VALUES
    (1, 1),
    (1, 3),
    (2, 3),
    (3, 2),
    (4, 1),
    (4, 4);

INSERT INTO ingredient_concerns (ingredient_id, concern_id, effect) VALUES
    (1, 1, 'helps'),
    (1, 2, 'neutral'),
    (2, 1, 'helps'),
    (2, 2, 'harms'),
    (3, 2, 'helps'),
    (4, 1, 'neutral');

INSERT INTO routine_products (routine_id, product_id, step_number, frequency) VALUES
    (1, 1, 1, 'daily'),
    (1, 2, 2, 'daily'),
    (2, 1, 1, 'daily'),
    (2, 3, 2, '3x a week'),
    (3, 4, 1, 'daily');