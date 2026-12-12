import csv
import random
import ast
from datetime import date, timedelta

random.seed(27)

#reading the csv files
def read_csv(filename):
    with open("data/" + filename, encoding="utf-8-sig") as file:
        return list(csv.DictReader(file))


#values to sql format
def sql(value):
    if isinstance(value, bool):
        return str(value).upper()

    if isinstance(value, (int, float)):
        return str(value)

    return "'" + str(value).replace("'", "''") + "'"


#writing insert statements
def insert(file, table, columns, rows):
    for row in rows:
        values = []

        for value in row:
            values.append(sql(value))

        file.write(
            f"INSERT INTO {table} ({columns}) "
            f"VALUES ({', '.join(values)});\n"
        )


#reading/cleaning kaggle data
sephora = read_csv("product_info.csv")
cosmetics = read_csv("cosmetics.csv")

products = []
seen = set()


def add_products(rows, source, category, limit):
    count = 0

    for row in rows:

        if source == "sephora":
            name = row["product_name"].strip()
            brand = row["brand_name"].strip()
            price = row["price_usd"]
            ingredients = row["ingredients"]
            label = row["tertiary_category"]

            if not label:
                label = row["secondary_category"]

            # sephora stores ingredients as a list
            try:
                parts = ast.literal_eval(ingredients)

                if not isinstance(parts, list) or len(parts) != 1:
                    continue

                ingredients = parts[0]

            except (ValueError, SyntaxError, TypeError):
                continue

        else:
            name = row["Name"].strip()
            brand = row["Brand"].strip()
            price = row["Price"]
            ingredients = row["Ingredients"]
            label = row["Label"]

        # check valid price
        try:
            price = round(float(price), 2)
        except ValueError:
            continue

        if not 0 < price <= 9999.99:
            continue

        # check missing or invalid information
        if not name or not brand or not ingredients:
            continue

        if len(name) > 150 or len(brand) > 100:
            continue

        # skip complicated ingredient lists
        if ":" in ingredients or "[" in ingredients:
            continue

        if "(" in ingredients or ")" in ingredients:
            continue

        # separate ingredients
        ingredient_list = []

        for item in ingredients.split(","):
            item = item.strip()

            if item and len(item) <= 150:
                ingredient_list.append(item)

        if len(ingredient_list) < 2:
            continue

        # avoid duplicate products
        key = (name.lower(), brand.lower())

        if key in seen:
            continue

        seen.add(key)

        products.append([
            name, brand, price, category,
            ingredient_list, label, source
        ])

        count += 1

        if count == limit:
            break

    print(source, category, count, "products imported")

# taking random data from datasets (300 total)
skincare = []
makeup = []

for row in sephora:
    if row["primary_category"] == "Skincare":
        skincare.append(row)

    elif row["primary_category"] == "Makeup":
        makeup.append(row)


add_products(skincare, "sephora", 1, 120)
add_products(makeup, "sephora", 2, 80)
add_products(cosmetics, "cosmetics", 1, 100)

print("Total products:", len(products))

#ID's & creating relationships
brands = {}
ingredients = {}

brand_rows = []
product_rows = []
ingredient_rows = []
product_ingredients = []

product_id = 1

for product in products:

    name = product[0]
    brand = product[1]
    price = product[2]
    category = product[3]
    ingredient_list = product[4]

    # create brand if it does not already exist
    brand_key = brand.lower()

    if brand_key not in brands:
        brand_id = len(brands) + 1
        brands[brand_key] = brand_id

        # synthetic cruelty-free status
        cruelty_free = random.choice([True, False])

        brand_rows.append(
            (brand_id, brand, cruelty_free)
        )

    brand_id = brands[brand_key]

    product_rows.append(
        (product_id, name, price, brand_id, category)
    )

    # creating ingredients and their relationships
    used = set()

    for ingredient in ingredient_list:

        key = ingredient.lower()

        if key not in ingredients:
            ingredient_id = len(ingredients) + 1
            ingredients[key] = ingredient_id

            ingredient_rows.append(
                (ingredient_id, ingredient)
            )

        ingredient_id = ingredients[key]

        # avoiding duplicate ingredient relationships
        if ingredient_id not in used:
            product_ingredients.append(
                (product_id, ingredient_id)
            )

            used.add(ingredient_id)

    product_id += 1

# generating sql file of chosen data
with open("kaggle_data.sql", "w", encoding="utf-8") as file:

    file.write("-- Kaggle product data\n")
    file.write("-- Cruelty-free values are synthetic\n")
    file.write("BEGIN;\n")

    insert(file, "categories",
           "category_id, category_name",
           [(1, "skincare"), (2, "makeup")])

    insert(file, "brands",
           "brand_id, brand_name, cruelty_free",
           brand_rows)

    insert(file, "products",
           "product_id, product_name, price, brand_id, category_id",
           product_rows)

    insert(file, "ingredients",
           "ingredient_id, ingredient_name",
           ingredient_rows)

    insert(file, "product_ingredients",
           "product_id, ingredient_id",
           product_ingredients)

    file.write("SELECT setval('categories_category_id_seq', 2);\n")

    file.write(
        f"SELECT setval('brands_brand_id_seq', {len(brands)});\n"
    )

    file.write(
        f"SELECT setval('products_product_id_seq', {len(products)});\n"
    )

    file.write(
        f"SELECT setval('ingredients_ingredient_id_seq', "
        f"{len(ingredients)});\n"
    )

    file.write("COMMIT;\n")

#adding synthetic users and user info (not included in downloaded kaggle files)
names = [
    "Maya Lin",
    "Jordan Patel",
    "Emma Chen",
    "Alex Rivera",
    "Noor Ali",
    "Sam Kim",
    "Avery Brooks",
    "Riley Park",
    "Sofia Garcia",
    "Liam Nguyen"
]

users = []

for i in range(len(names)):
    users.append(
        (i + 1, names[i], f"user{i + 1}@example.com")
    )


skin_concerns = [
    (1, "acne", "Breakouts and blemishes"),
    (2, "dryness", "Dry or flaky skin"),
    (3, "oiliness", "Excess oil"),
    (4, "sensitivity", "Skin prone to irritation"),
    (5, "redness", "Visible redness"),
    (6, "dark spots", "Uneven pigmentation"),
    (7, "wrinkles", "Visible fine lines"),
    (8, "uneven texture", "Uneven skin texture")
]


user_concerns = []

for user in users:
    user_id = user[0]

    selected = random.sample(range(1, 9), 2)

    for concern_id in selected:
        user_concerns.append(
            (user_id, concern_id)
        )

#synthetic ingredient effects
ingredient_concerns = []

selected_ingredients = random.sample(
    list(ingredients.values()),
    min(40, len(ingredients))
)

for ingredient_id in selected_ingredients:

    selected_concerns = random.sample(range(1, 9), 3)

    for concern_id in selected_concerns:

        effect = random.choice([
            "helps", "harms", "neutral"
        ])

        ingredient_concerns.append(
            (ingredient_id, concern_id, effect)
        )

#synthetic rountines
routines = []
routine_products = []
user_products = []

routine_id = 1

#group skincare products by routine step
steps = {
    1: [],
    2: [],
    3: [],
    4: [],
    5: []
}

for i in range(len(products)):

    product = products[i]
    product_id = i + 1
    category = product[3]
    label = product[5].lower()

    if category != 1:
        continue

    if "cleanser" in label:
        steps[1].append(product_id)

    elif "toner" in label:
        steps[2].append(product_id)

    elif "serum" in label or "treatment" in label:
        steps[3].append(product_id)

    elif "moisturizer" in label:
        steps[4].append(product_id)

    elif "sunscreen" in label or "sun protect" in label:
        steps[5].append(product_id)


for user in users:

    user_id = user[0]
    owned = set()

    #last user without routines
    if user_id < len(users):

        for period in ["AM", "PM"]:

            if period == "AM":
                routine_name = "Morning Routine"
                routine_steps = [1, 3, 4, 5]
            else:
                routine_name = "Evening Routine"
                routine_steps = [1, 2, 3, 4]

            routines.append(
                (routine_id, routine_name, user_id, period)
            )

            for step in routine_steps:

                if steps[step]:
                    product_id = random.choice(steps[step])

                    routine_products.append(
                        (routine_id, product_id, step, "daily")
                    )

                    owned.add(product_id)

            routine_id += 1

    #add products to personal shelf
    extra_products = random.sample(
        range(1, len(products) + 1),
        min(5, len(products))
    )

    for product_id in extra_products:
        owned.add(product_id)

    # inventory information
    for product_id in sorted(owned):

        quantity = random.randint(1, 3)

        purchase = date.today() - timedelta(days=180)

        expiration = date.today() + timedelta(
            days=random.choice([-10, 15, 90, 180])
        )

        user_products.append(
            (user_id, product_id, quantity, purchase, expiration)
        )


with open("synthetic_data.sql", "w", encoding="utf-8") as file:

    file.write("-- Synthetic test data\n")
    file.write("-- Ingredient effects are fictional\n")
    file.write("BEGIN;\n")

    insert(file, "users",
           "user_id, user_name, email",
           users)

    insert(file, "skin_concerns",
           "concern_id, concern_name, description",
           skin_concerns)

    insert(file, "routines",
           "routine_id, routine_name, user_id, routine_time",
           routines)

    insert(file, "user_skin_concerns",
           "user_id, concern_id",
           user_concerns)

    insert(file, "user_products",
           "user_id, product_id, quantity, purchase_date, expiration_date",
           user_products)

    insert(file, "routine_products",
           "routine_id, product_id, step_number, frequency",
           routine_products)

    insert(file, "ingredient_concerns",
           "ingredient_id, concern_id, effect",
           ingredient_concerns)

    file.write(
        f"SELECT setval('users_user_id_seq', {len(users)});\n"
    )

    file.write(
        "SELECT setval('skin_concerns_concern_id_seq', 8);\n"
    )

    file.write(
        f"SELECT setval('routines_routine_id_seq', {len(routines)});\n"
    )

    file.write("COMMIT;\n")


print("Products:", len(products))
print("Brands:", len(brands))
print("Ingredients:", len(ingredients))
print("Users:", len(users))
print("Routines:", len(routines))

print("SQL files successfully generated!")