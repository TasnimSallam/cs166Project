DROP TABLE IF EXISTS routine_products;
DROP TABLE IF EXISTS user_skin_concerns;
DROP TABLE IF EXISTS user_products;
DROP TABLE IF EXISTS ingredient_concerns;
DROP TABLE IF EXISTS product_ingredients;
DROP TABLE IF EXISTS routines;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS skin_concerns;
DROP TABLE IF EXISTS ingredients;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS brands;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    user_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE brands (
    brand_id SERIAL PRIMARY KEY,
    brand_name VARCHAR(100) NOT NULL UNIQUE,
    cruelty_free BOOLEAN NOT NULL
);

CREATE TABLE categories (
    category_id SERIAL PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    CHECK (category_name IN ('skincare', 'makeup'))
);

CREATE TABLE products (
    product_id SERIAL PRIMARY KEY,
    product_name VARCHAR(150) NOT NULL,
    price NUMERIC(6, 2) NOT NULL CHECK (price > 0),
    brand_id INT NOT NULL REFERENCES brands(brand_id),
    category_id INT NOT NULL REFERENCES categories(category_id)
);

CREATE TABLE ingredients (
    ingredient_id SERIAL PRIMARY KEY,
    ingredient_name VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE skin_concerns (
    concern_id SERIAL PRIMARY KEY,
    concern_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL
);

CREATE TABLE routines (
    routine_id SERIAL PRIMARY KEY,
    routine_name VARCHAR(100) NOT NULL,
    user_id INT NOT NULL REFERENCES users(user_id),
    routine_time VARCHAR(10) NOT NULL CHECK (routine_time IN ('AM', 'PM')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, routine_name, routine_time)
);

-- many to many tables
CREATE TABLE user_products (
    user_id INT NOT NULL REFERENCES users(user_id),
    product_id INT NOT NULL REFERENCES products(product_id),
    quantity INT NOT NULL CHECK (quantity > 0),
    purchase_date DATE,
    expiration_date DATE,
    PRIMARY KEY (user_id, product_id),
    CHECK (expiration_date >= purchase_date)
);

CREATE TABLE user_skin_concerns (
    user_id INT NOT NULL REFERENCES users(user_id),
    concern_id INT NOT NULL REFERENCES skin_concerns(concern_id),
    PRIMARY KEY (user_id, concern_id)
);

CREATE TABLE routine_products (
    routine_id INT NOT NULL REFERENCES routines(routine_id),
    product_id INT NOT NULL REFERENCES products(product_id),
    step_number INT NOT NULL CHECK (step_number > 0),
    frequency VARCHAR(50) NOT NULL,
    PRIMARY KEY (routine_id, product_id)
);

CREATE TABLE product_ingredients (
    product_id INT NOT NULL REFERENCES products(product_id),
    ingredient_id INT NOT NULL REFERENCES ingredients(ingredient_id),
    PRIMARY KEY (product_id, ingredient_id)
);

CREATE TABLE ingredient_concerns (
    ingredient_id INT NOT NULL REFERENCES ingredients(ingredient_id),
    concern_id INT NOT NULL REFERENCES skin_concerns(concern_id),
    effect VARCHAR(20) NOT NULL CHECK (effect IN ('helps', 'harms', 'neutral')),
    PRIMARY KEY (ingredient_id, concern_id)
);

-- indexes for foreign keys
CREATE INDEX idx_products_brand ON products(brand_id);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_routines_user ON routines(user_id);
CREATE INDEX idx_routine_products_product ON routine_products(product_id);
CREATE INDEX idx_product_ingredients_ingredient ON product_ingredients(ingredient_id);