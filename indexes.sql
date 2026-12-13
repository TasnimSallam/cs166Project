-- Query 1 index

CREATE INDEX idx_skin_concerns_lower_comp
ON skin_concerns (LOWER(concern_name));

CREATE INDEX idx_ingredient_concerns_concernID
ON ingredient_concerns (concern_id);


-- Query 5 index

CREATE INDEX idx_products_price
ON products (price DESC);