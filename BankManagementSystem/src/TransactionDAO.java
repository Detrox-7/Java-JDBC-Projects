import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO responsible for transaction-history operations.
 */
public class TransactionDAO {

    /**
     * Inserts a transaction using the caller's connection.
     * The caller controls commit and rollback.
     */
    public void logTransaction(Connection connection, int accountId,
                               String type, java.math.BigDecimal amount,
                               String description) throws SQLException {

        String sql = "INSERT INTO transactions "
                + "(account_id, txn_type, amount, description) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setString(4, description);
            ps.executeUpdate();
        }
    }

    /**
     * Displays the five most recent transactions for an account.
     * The account existence check and statement query use one connection.
     */
    public void miniStatement(int accountId) throws SQLException {
        String accountSql =
                "SELECT account_id FROM accounts WHERE account_id = ?";
        String txnSql = "SELECT txn_id, txn_type, amount, txn_date, description "
                + "FROM transactions WHERE account_id = ? "
                + "ORDER BY txn_date DESC, txn_id DESC LIMIT 5";

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement accountPs =
                         con.prepareStatement(accountSql)) {
                accountPs.setInt(1, accountId);

                try (ResultSet accountRs = accountPs.executeQuery()) {
                    if (!accountRs.next()) {
                        System.out.println("Account not found.");
                        return;
                    }
                }
            }

            System.out.println("\n================ MINI STATEMENT ================");
            System.out.printf("%-8s %-10s %-12s %-22s %s%n",
                    "Txn ID", "Type", "Amount", "Date", "Description");

            boolean found = false;

            try (PreparedStatement txnPs = con.prepareStatement(txnSql)) {
                txnPs.setInt(1, accountId);

                try (ResultSet rs = txnPs.executeQuery()) {
                    while (rs.next()) {
                        found = true;
                        System.out.printf("%-8d %-10s %-12s %-22s %s%n",
                                rs.getInt("txn_id"),
                                rs.getString("txn_type"),
                                rs.getBigDecimal("amount"),
                                rs.getTimestamp("txn_date"),
                                rs.getString("description"));
                    }
                }
            }

            if (!found) {
                System.out.println("No transactions found for this account.");
            }
        }
    }
}
