# cs166 Final Project: Beauty & Skincare Products Database

## Overview

This project is a Beauty & Skincare postgreSQL database for users to be able to filter through products, create their own routines, and check the relationship between a product/ingredient and their skin_concern.

It has four main tabs the user can use:

- **My Profile:** Allows the user to create and select user accounts and manage skin concerns.
- **My Product Shelf:** The user can view and manage their personally owned products.
- **My Routines:** User can manage routines, routine steps, and access database reports on their routines, such as total price of one.
- **Discover Products:** User can browse, filter, search, insert, update, and delete products from the database.


## Technology & Languages Used

- Java
- JDBC
- PostgreSQL
- Python
- Datasets from Kaggle (synthesized)

## Data

Main Source: Two public Kaggle Datasets

1. [Sephora Products and Skincare Reviews](https://www.kaggle.com/datasets/nadyinky/sephora-products-and-skincare-reviews)
2. [Cosmetics Datasets](https://www.kaggle.com/datasets/kingabzpro/cosmetics-datasets)

These datasets provided thousands of entries on skincare and cosmetics with product names, brands, prices, categories, and ingredients.

However, since more informatio is needed for this application to run (such as routine step, skin concern, etc.), extra data is synthesized/filled in using python.

Synthetically generated data: User accounts, skin concerns, personal inventories, routines, and ingredient-effect relationships.

## User Requirements

To run this application, the user needs:
- Java JDK
- PostgreSQL
- PostgreSQL JDBC Driver
- Python (if regenerating the SQL data files again, however they're already generated)

## Reproducibility and Setup

To configure and run this application from beginning to end:

### 1. Get the Project Files

clone repository:

```bash
git clone https://github.com/TasnimSallam/cs166Project.git
```

navigate into directory: 

```bash
cd cs166Project
```

### 2. Generate the SQL data files (Not required; Do only if regenerating Dataset)

If regenerating Dataset:

Run:

```bash
python3 data/generate_data.py
```

Files that should be generated:

- `kaggle_data.sql`
- `synthetic_data.sql`



### 3. Create PostgreSQL database

Create a new database dedicated to this project:

```bash
createdb -h YOUR_HOST -p YOUR_PORT -U YOUR_USERNAME skincare_db
```

(insert your own host name, port number, username)

### 4: Create database tables

Connect to the now created database:

```bash
psql -h YOUR_HOST -p YOUR_PORT -U YOUR_USERNAME -d skincare_db
```

Execute the schema file:

```sql
\i dbcreation.sql
```

Now this should have created the 12 relational tables, primary keys, foreign keys, integrity constraints, and indexes.

### 5: Populate Database

Execute the SQL files in this order:

```sql
\i data/kaggle_data.sql
```

This populates the product catalog, brands, ingredients, and product-ingredient relationships.


```sql
\i data/synthetic_data.sql
```

This populates the synthetically filled user accounts, skin concerns, routines, personal inventories, and ingredient-effect relationships.


### 6: Verify Correctness (optional)

Now verify that data was imported. Run these one by one in PostgreSQL:

```sql
SELECT COUNT(*) FROM products;
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM routines;
SELECT COUNT(*) FROM ingredients;
```

Exit PostgreSQL:

```sql
\q
```


### 7: Configure Database Connection to JAVA

`DbConnection.java` established a JDBC connection to PostgreSQL with a default setting.

It contains:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`

Change these with your own credentials if applicable, if not, use the default DbConnection settings.

Example for using user's own credentials:

```bash
export DB_URL="jdbc:postgresql://localhost:PORT_NUMBER/skincare_db"
export DB_USER="YOUR_USERNAME"
export DB_PASSWORD="YOUR_PASSWORD"
```


### 8: Compile & Run Application

first, compile java files:

```bash
javac -cp ".:DRIVER_FILE_NAME.jar" Gui.java SkincareQueries.java DbConnection.java
```

Run application:

```bash
java -cp ".:DRIVER_FILE_NAME.jar" Gui
```


### Key things to keep in mind while using:

**Architecture/schema:**

There are 12 relational tables:

Main entity tables:
- users
- brands
- products
- categories
- ingredients
- skin_concerns
- routines

Junction tables:
- user_products
- user_skin_concerns
- routine_products
- product_ingredients
- ingredient_concerns


**Additional Notes for reproducing application**

- Use a new, dedicated PostgreSQL database when following the setup instructions.
- Execute the SQL files in the exact order.
- The generated SQL files are included, so this database can be recreated and used without running the Python script.
- A graphical environment is required to launch the Java Swing application.


## Testing / Data Integrity:

Test case:
- Blank product name
- Invalid price
- Missing parent ID
- Referenced delete
- Duplicate routine step


still remaining things:
- specify data integrity (handling invalid data, and violiations of constraint) (I already have NOT NULL, UNIQUE, etc)
- comments


testing and data integrity section:
- non positive price for product
