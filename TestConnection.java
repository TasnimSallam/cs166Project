import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TestConnection {
    public static void main(String[] args) {
        String sql = "SELECT COUNT(*) AS product_count FROM products";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("Connected! Products in DB: " + rs.getInt("product_count"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
