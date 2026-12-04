import java.sql.*;
import java.math.BigDecimal;

public class Exercise10_Transaction {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement("SELECT balance FROM accounts WHERE id=?")) {
                    p.setInt(1, 1);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next() || r.getBigDecimal(1).compareTo(new BigDecimal("500")) < 0)
                            throw new Exception("Missing account or insufficient funds.");
                    }
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE accounts SET balance=balance-500 WHERE id=1")) {
                    if (p.executeUpdate() != 1)
                        throw new Exception("Debit failed.");
                }
                try (PreparedStatement p = c.prepareStatement("UPDATE accounts SET balance=balance+500 WHERE id=2")) {
                    if (p.executeUpdate() != 1)
                        throw new Exception("Destination account missing.");
                }
                c.commit();
                System.out.println("Transfer committed.");
            } catch (Exception e) {
                c.rollback();
                System.out.println("Rolled back: " + e.getMessage());
            } finally {
                c.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
