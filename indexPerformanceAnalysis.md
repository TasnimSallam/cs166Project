# Indexing and Performance


## Query 1: Searching Products By Skin Concern

- This query joins five tables (products, product_ingredients, ingredients, ingredient_concerns, and skin_concerns), looks for a match without case sensitivity using LOWER, and sorts by product name.
- An index may improve this query because we can avoid a full scan of things for comparisons and filtering done in this query.

I created the indexes:

```
CREATE INDEX idx_skin_concerns_lower_comp
ON skin_concerns (LOWER(concern_name));

CREATE INDEX idx_ingredient_concerns_concernID
ON ingredient_concerns (concern_id);
```

The first is for the case sensitive searches for comparisons of concern names that gets done in this query, and the second index is for locating ingredients with a concern_id.

- My execution plan was examined using `EXPLAIN ANALYZE`, where I did scans on skin_concerns, ingredient_concerns, and indexes from phase 1 that I've had implemented.


{insert screenshot}

- Before indexing runtime:

{screenshot}

- After indexing runtime:

{screenshot}

(There is really no difference between the two, telling us that the indexes didn't help much.)

## Query 5: Ranking / Ordering Highest-Priced Products

- This query ranks products based on their prices in descending order using RANK(), since sorting by rank takes time, I created an index on price in descending order.

```
CREATE INDEX idx_products_price
ON products (price DESC);
```

- Using `EXPLAIN ANALYZE`, Before Indexing:

{screenshot}

- After indexing:

{screenshot}

This index as well barely has a difference between the two runtimes, telling us it doesn't help much with making this query faster.