import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * DAO responsible for account-related database operations.
 */
public class AccountDAO {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    private void validateAmount(BigDecimal amount) {
        validateNonNegativeAmount(amount);
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }

    private void validateNonNegativeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0
                || amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount must be non-negative and have at most two decimal places.");
        }

        BigDecimal normalized = amount.setScale(2);
        if (normalized.precision() > 12) {
            throw new IllegalArgumentException(
                    "Amount exceeds the maximum supported DECIMAL(12,2) value.");
        }
    }

    private void checkAccountExists(Connection con, int accountId)
            throws SQLException {
        String sql = "SELECT account_id FROM accounts WHERE account_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Account not found: " + accountId);
                }
            }
        }
    }

    /**
     * Creates an account and records an initial deposit, if supplied.
     * Both inserts are committed or rolled back together.
     */
    public int createAccount(Account account) throws SQLException {
        validateNonNegativeAmount(account.getBalance());

        String sql = "INSERT INTO accounts "
                + "(account_holder, email, balance, account_type, created_date) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                int accountId;

                try (PreparedStatement ps = con.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, account.getAccountHolder());
                    ps.setString(2, account.getEmail());
                    ps.setBigDecimal(3, account.getBalance().setScale(2));
                    ps.setString(4, account.getAccountType());
                    ps.setDate(5, account.getCreatedDate());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "Account created but generated ID was not returned.");
                        }
                        accountId = keys.getInt(1);
                    }
                }

                if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                    transactionDAO.logTransaction(
                            con, accountId, "CREDIT",
                            account.getBalance().setScale(2),
                            "Initial deposit");
                }

                con.commit();
                return accountId;

            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(con, e);
                throw e;
            }
        }
    }

    public void deposit(int accountId, BigDecimal amount) throws SQLException {
        validateAmount(amount);

        String sql = "UPDATE accounts SET balance = balance + ? "
                + "WHERE account_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                int rows;

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setBigDecimal(1, amount.setScale(2));
                    ps.setInt(2, accountId);
                    rows = ps.executeUpdate();
                }

                if (rows == 0) {
                    throw new SQLException("Account not found: " + accountId);
                }

                transactionDAO.logTransaction(
                        con, accountId, "CREDIT",
                        amount.setScale(2), "Cash deposit");

                con.commit();

            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(con, e);
                throw e;
            }
        }
    }

    public void withdraw(int accountId, BigDecimal amount)
            throws SQLException, InsufficientBalanceException {
        validateAmount(amount);

        String sql = "UPDATE accounts SET balance = balance - ? "
                + "WHERE account_id = ? AND balance >= ?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                int rows;

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setBigDecimal(1, amount.setScale(2));
                    ps.setInt(2, accountId);
                    ps.setBigDecimal(3, amount.setScale(2));
                    rows = ps.executeUpdate();
                }

                if (rows == 0) {
                    checkAccountExists(con, accountId);
                    throw new InsufficientBalanceException(
                            "Insufficient balance in account " + accountId + ".");
                }

                transactionDAO.logTransaction(
                        con, accountId, "DEBIT",
                        amount.setScale(2), "Cash withdrawal");

                con.commit();

            } catch (SQLException | InsufficientBalanceException
                     | RuntimeException e) {
                rollbackQuietly(con, e);
                throw e;
            }
        }
    }

    /**
     * Transfers money atomically. Both balance updates and both history
     * records are part of the same database transaction.
     */
    public void transfer(int fromId, int toId, BigDecimal amount)
            throws SQLException, InsufficientBalanceException {
        validateAmount(amount);

        if (fromId <= 0 || toId <= 0) {
            throw new IllegalArgumentException("Account IDs must be positive.");
        }
        if (fromId == toId) {
            throw new IllegalArgumentException(
                    "Sender and receiver accounts must be different.");
        }

        String debitSql = "UPDATE accounts SET balance = balance - ? "
                + "WHERE account_id = ? AND balance >= ?";
        String creditSql = "UPDATE accounts SET balance = balance + ? "
                + "WHERE account_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                // Check both accounts before changing either balance.
                checkAccountExists(con, fromId);
                checkAccountExists(con, toId);

                try (PreparedStatement debit = con.prepareStatement(debitSql)) {
                    debit.setBigDecimal(1, amount.setScale(2));
                    debit.setInt(2, fromId);
                    debit.setBigDecimal(3, amount.setScale(2));

                    if (debit.executeUpdate() == 0) {
                        throw new InsufficientBalanceException(
                                "Insufficient balance in sender account.");
                    }
                }

                try (PreparedStatement credit = con.prepareStatement(creditSql)) {
                    credit.setBigDecimal(1, amount.setScale(2));
                    credit.setInt(2, toId);

                    if (credit.executeUpdate() != 1) {
                        throw new SQLException(
                                "Receiver account could not be credited.");
                    }
                }

                transactionDAO.logTransaction(
                        con, fromId, "DEBIT", amount.setScale(2),
                        "Transfer to account " + toId);

                transactionDAO.logTransaction(
                        con, toId, "CREDIT", amount.setScale(2),
                        "Transfer from account " + fromId);

                con.commit();
                System.out.println("Transfer completed successfully.");

            } catch (SQLException | InsufficientBalanceException
                     | RuntimeException e) {
                rollbackQuietly(con, e);
                throw e;
            }
        }
    }

    public void viewAccount(int accountId) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Account not found.");
                    return;
                }

                System.out.println("\n========== ACCOUNT DETAILS ==========");
                System.out.println("Account ID    : " + rs.getInt("account_id"));
                System.out.println("Holder        : " + rs.getString("account_holder"));
                System.out.println("Email         : " + rs.getString("email"));
                System.out.println("Balance       : Rs. " + rs.getBigDecimal("balance"));
                System.out.println("Account Type  : " + rs.getString("account_type"));
                System.out.println("Created Date  : " + rs.getDate("created_date"));
            }
        }
    }

    /**
     * Displays column names dynamically using ResultSetMetaData.
     */
    public void viewAllAccounts() throws SQLException {
        String sql = "SELECT * FROM accounts ORDER BY account_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            System.out.println("\n================ ALL ACCOUNTS ================");
            for (int i = 1; i <= columnCount; i++) {
                System.out.printf("%-22s", meta.getColumnLabel(i));
            }
            System.out.println();

            boolean found = false;
            while (rs.next()) {
                found = true;
                for (int i = 1; i <= columnCount; i++) {
                    System.out.printf("%-22s", rs.getString(i));
                }
                System.out.println();
            }

            if (!found) {
                System.out.println("No accounts available.");
            }
        }
    }

    /**
     * Inserts multiple accounts in one JDBC batch and records each
     * non-zero initial deposit in the same transaction.
     */
    public void batchCreateAccounts(List<Account> accounts)
            throws SQLException {
        if (accounts == null || accounts.isEmpty()) {
            throw new IllegalArgumentException("Account list cannot be empty.");
        }

        String sql = "INSERT INTO accounts "
                + "(account_holder, email, balance, account_type, created_date) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                for (Account account : accounts) {
                    validateNonNegativeAmount(account.getBalance());
                    ps.setString(1, account.getAccountHolder());
                    ps.setString(2, account.getEmail());
                    ps.setBigDecimal(3, account.getBalance().setScale(2));
                    ps.setString(4, account.getAccountType());
                    ps.setDate(5, account.getCreatedDate());
                    ps.addBatch();
                }

                int[] results = ps.executeBatch();

                // Read generated account IDs in batch insertion order.
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    int index = 0;
                    while (keys.next() && index < accounts.size()) {
                        Account account = accounts.get(index);
                        int accountId = keys.getInt(1);

                        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                            transactionDAO.logTransaction(
                                    con, accountId, "CREDIT",
                                    account.getBalance().setScale(2),
                                    "Initial deposit (batch creation)");
                        }
                        index++;
                    }

                    if (index != accounts.size()) {
                        throw new SQLException(
                                "Could not retrieve all generated account IDs.");
                    }
                }

                con.commit();
                System.out.println("Batch completed. Accounts created: "
                        + results.length);

            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(con, e);
                throw e;
            }
        }
    }

    /**
     * Bonus: demonstrates an updatable ResultSet.
     * This administrative/demo method directly sets the balance and does
     * not create a transaction-history entry. Use deposit/withdraw for
     * normal banking operations.
     */
    public void updateBalanceUsingResultSet(int accountId,
                                            BigDecimal newBalance)
            throws SQLException {
        if (newBalance == null || newBalance.compareTo(BigDecimal.ZERO) < 0
                || newBalance.scale() > 2
                || newBalance.setScale(2).precision() > 12) {
            throw new IllegalArgumentException(
                    "New balance must be non-negative and fit DECIMAL(12,2).");
        }

        String sql = "SELECT account_id, balance FROM accounts "
                + "WHERE account_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql,
                     ResultSet.TYPE_SCROLL_INSENSITIVE,
                     ResultSet.CONCUR_UPDATABLE)) {
            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Account not found.");
                    return;
                }

                rs.updateBigDecimal("balance", newBalance.setScale(2));
                rs.updateRow();
                System.out.println("Balance updated using Updatable ResultSet.");
            }
        }
    }

    private void rollbackQuietly(Connection con, Exception original) {
        try {
            con.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }
}
