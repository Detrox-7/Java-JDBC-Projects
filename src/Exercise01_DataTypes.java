import java.sql.*;
import java.math.BigDecimal;

public class Exercise01_DataTypes {
    public static void main(String[] a) {
        String q = "INSERT INTO products(name,price,created_date) VALUES(?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            p.setString(1, "Laptop");
            p.setBigDecimal(2, new BigDecimal("45999.50"));
            p.setDate(3, Date.valueOf("2026-12-04"));
            System.out.println(p.executeUpdate() + " product inserted.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
