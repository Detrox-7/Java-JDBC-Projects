import java.sql.*;
import java.math.BigDecimal;

public class Exercise11_Savepoint {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            Savepoint sp = null;
            try {
                try (PreparedStatement p = c.prepareStatement("UPDATE accounts SET balance=balance-100 WHERE id=1")) {
                    p.executeUpdate();
                }
                sp = c.setSavepoint("AfterDebit");
                try (PreparedStatement p = c
                        .prepareStatement("UPDATE accounts SET balance=balance+100 WHERE id=9999")) {
                    if (p.executeUpdate() == 0)
                        throw new Exception("Account 9999 does not exist.");
                }
                c.commit();
                System.out.println("Committed.");
            } catch (Exception e) {
                if (sp != null) {
                    c.rollback(sp);
                    c.commit();
                    System.out.println("Rolled back to savepoint; earlier debit was committed.");
                } else {
                    c.rollback();
                    System.out.println("Full rollback.");
                }
            } finally {
                c.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
