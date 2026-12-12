import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SkincareQueries {

    public List<String> listProducts() throws SQLException {
        String sql = "SELECT product_id, product_name, price FROM products ORDER BY product_id";
        List<String> rows = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(String.format(
                    "#" + rs.getInt("product_id")
                    + " | " + rs.getString("product_name")
                    + " ($" + rs.getDouble("price") + ")"
                ));
            }
        }
        return rows;
    }
    
    public int insertProduct(int brandId, int categoryId, String productName, double price)
            throws SQLException {
        String sql = "INSERT INTO products (brand_id, category_id, product_name, price) "
                + "VALUES (?, ?, ?, ?) "
                + "RETURNING product_id";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, brandId);
            ps.setInt(2, categoryId);
            ps.setString(3, productName);
            ps.setDouble(4, price);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("product_id") : -1;
            }
        }
    }

    //updating price of product
    public boolean updatePrice(int productId, double newPrice) throws SQLException {
        String sql = "UPDATE products SET price = ? WHERE product_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, newPrice);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    //query to delte product
    public boolean deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        }
    }

    //Query 1:multi-relation join searching products by skin concern
    public List<String> findProductsByConcern(String concernName) throws SQLException {
        String sql = "SELECT DISTINCT p.product_id, p.product_name, p.price, i.ingredient_name "
                + "FROM products p "
                + "JOIN product_ingredients pi ON p.product_id = pi.product_id "
                + "JOIN ingredients i ON pi.ingredient_id = i.ingredient_id "
                + "JOIN ingredient_concerns ic ON i.ingredient_id = ic.ingredient_id "
                + "JOIN skin_concerns sc ON ic.concern_id = sc.concern_id "
                + "WHERE LOWER(sc.concern_name) = LOWER(?) "
                + "ORDER BY p.product_name";

        List<String> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, concernName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String line = "#" + rs.getInt("product_id") + " | "
                            + rs.getString("product_name") + " ($"
                            + String.format("%.2f", rs.getDouble("price"))
                            + ") - target ingredient: " + rs.getString("ingredient_name");
                    list.add(line);
                }
            }
        }
        return list;
    }

    //query to search across related entities- products, brands, categories
    public List<String> searchProductsDetailed(String keyword) throws SQLException {
        String sql = "SELECT p.product_id, p.product_name, p.price, b.brand_name, c.category_name "
                + "FROM products p "
                + "JOIN brands b ON p.brand_id = b.brand_id "
                + "JOIN categories c ON p.category_id = c.category_id "
                + "WHERE LOWER(p.product_name) LIKE LOWER(?) "
                + "   OR LOWER(b.brand_name) LIKE LOWER(?) "
                + "   OR LOWER(c.category_name) LIKE LOWER(?) "
                + "ORDER BY p.product_id";

        String pattern = "%" + keyword + "%";
        List<String> rows = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(String.format("#%d | %s | %s (%s) - $%.2f",
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("brand_name"),
                            rs.getString("category_name"),
                            rs.getDouble("price")));
                }
            }
        }
        return rows;
    }

    //query to add product to routine
    public boolean addProductToRoutine(int routineId, int productId, int stepNumber, String frequency)
            throws SQLException {
        String sql = "INSERT INTO routine_products (routine_id, product_id, step_number, frequency) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, routineId);
            ps.setInt(2, productId);
            ps.setInt(3, stepNumber);
            ps.setString(4, frequency);
            return ps.executeUpdate() > 0;
        }
    }

    //query to update routine
    public boolean updateRoutineStepNumber(int routineId, int productId, int newStepNumber)
            throws SQLException {
        String sql = "UPDATE routine_products SET step_number = ? "
                + "WHERE routine_id = ? AND product_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, newStepNumber);
            ps.setInt(2, routineId);
            ps.setInt(3, productId);
            return ps.executeUpdate() > 0;
        }
    }

    //query to remove product from routine
    public boolean removeProductFromRoutine(int routineId, int productId) throws SQLException {
        String sql = "DELETE FROM routine_products WHERE routine_id = ? AND product_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, routineId);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    //Query 2:aggregate query with COUNT and SUM per routine
    public List<String> summarizeRoutines() throws SQLException {
        String sql = "SELECT r.routine_id, r.routine_name, "
                + "COUNT(rp.product_id) AS item_count, "
                + "SUM(p.price) AS total_price "
                + "FROM routines r "
                + "LEFT JOIN routine_products rp ON r.routine_id = rp.routine_id "
                + "LEFT JOIN products p ON rp.product_id = p.product_id "
                + "GROUP BY r.routine_id, r.routine_name "
                + "ORDER BY r.routine_id";

        List<String> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String line = "Routine #" + rs.getInt("routine_id")
                        + " (" + rs.getString("routine_name") + "): "
                        + rs.getInt("item_count") + " items, $"
                        + String.format("%.2f", rs.getDouble("total_price")) + " total";
                list.add(line);
            }
        }
        return list;
    }

    // Query 3:correlated subquery comparing product price to category average
    public List<String> productsAboveCategoryAverage() throws SQLException {
        String sql = "SELECT p.product_id, p.product_name, c.category_name, p.price "
                + "FROM products p "
                + "JOIN categories c ON p.category_id = c.category_id "
                + "WHERE p.price > ("
                + "    SELECT AVG(p2.price) FROM products p2 WHERE p2.category_id = p.category_id"
                + ") "
                + "ORDER BY p.price DESC";

        List<String> rows = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(String.format("#%d %s [%s]: $%.2f",
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("category_name"),
                        rs.getDouble("price")));
            }
        }
        return rows;
    }

    // Query 4:complex condition checking ingredients linked to concern with no 'harms' effect
    public List<String> ingredientsNeverHarmingConcern(String concernName) throws SQLException {
        String sql = "SELECT i.ingredient_id, i.ingredient_name "
                + "FROM ingredients i "
                + "WHERE EXISTS ("
                + "    SELECT 1 FROM ingredient_concerns ic "
                + "    JOIN skin_concerns sc ON ic.concern_id = sc.concern_id "
                + "    WHERE ic.ingredient_id = i.ingredient_id "
                + "      AND LOWER(sc.concern_name) = LOWER(?)"
                + ") "
                + "AND NOT EXISTS ("
                + "    SELECT 1 FROM ingredient_concerns ic2 "
                + "    WHERE ic2.ingredient_id = i.ingredient_id "
                + "      AND ic2.effect = 'harms'"
                + ") "
                + "ORDER BY i.ingredient_name";

        List<String> rows = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, concernName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add("#" + rs.getInt("ingredient_id") + " | " + rs.getString("ingredient_name"));
                }
            }
        }
        return rows;
    }

    // Query 5:ranking / ordering highest-priced products
    public List<String> topPricedProducts(int limitCount) throws SQLException {
        String sql = "SELECT RANK() OVER (ORDER BY p.price DESC) AS price_rank, "
                + "p.product_name, b.brand_name, p.price "
                + "FROM products p "
                + "JOIN brands b ON p.brand_id = b.brand_id "
                + "ORDER BY price_rank, p.product_name "
                + "LIMIT ?";

        List<String> rows = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limitCount);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(String.format("Rank #%d: %s (%s) - $%.2f",
                            rs.getInt("price_rank"),
                            rs.getString("product_name"),
                            rs.getString("brand_name"),
                            rs.getDouble("price")));
                }
            }
        }
        return rows;
    }

    // Query 6: domain report on owned user products and expiration dates
    public List<String> userInventoryExpirationReport() throws SQLException {
        String sql = "SELECT u.user_name, p.product_name, up.quantity, up.expiration_date "
                + "FROM user_products up "
                + "JOIN users u ON up.user_id = u.user_id "
                + "JOIN products p ON up.product_id = p.product_id "
                + "ORDER BY up.expiration_date ASC NULLS LAST, u.user_name";

        List<String> rows = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(String.format("%s owns %dx %s (expires: %s)",
                        rs.getString("user_name"),
                        rs.getInt("quantity"),
                        rs.getString("product_name"),
                        rs.getDate("expiration_date")));
            }
        }
        return rows;
    }

    public static String friendlyError(SQLException e) {
        String code = e.getSQLState();
        if ("23505".equals(code)) { //check for UNIQUEness
            return "Duplicate entry: that record or routine step already exists.";
        }
        if ("23503".equals(code)) { //foreignk key check, parent id DNE
            return "Foreign key error: check that the ID exists or remove linked rows first.";
        }
        if ("23514".equals(code)) { //check condition fialed
            return "Check constraint failed: check your numbers and fields.";
        }
		if ("23502".equals(code)) { //required column got null return
            return "Missing required value: please fill in all required fields.";
        }
        return "Database error (" + code + "): " + e.getMessage();
    }
}
