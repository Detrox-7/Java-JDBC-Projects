import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Console menu for the Bank Account Management System.
 */
public class BankApp {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final AccountDAO ACCOUNT_DAO = new AccountDAO();
    private static final TransactionDAO TRANSACTION_DAO = new TransactionDAO();

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("       BANK ACCOUNT MANAGEMENT SYSTEM");
        System.out.println("==========================================");

        while (true) {
            printMenu();

            try {
                int choice = readInt("Enter your choice: ");

                switch (choice) {
                    case 1:
                        createAccount();
                        break;
                    case 2:
                        deposit();
                        break;
                    case 3:
                        withdraw();
                        break;
                    case 4:
                        transfer();
                        break;
                    case 5:
                        viewAccount();
                        break;
                    case 6:
                        ACCOUNT_DAO.viewAllAccounts();
                        break;
                    case 7:
                        miniStatement();
                        break;
                    case 8:
                        batchCreateAccounts();
                        break;
                    case 9:
                        System.out.println(
                                "Thank you for using the banking system.");
                        SCANNER.close();
                        return;
                    default:
                        System.out.println("Invalid choice. Select 1 to 9.");
                }

            } catch (InsufficientBalanceException e) {
                System.out.println("Transaction failed: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (SQLException e) {
                printSqlException(e);
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=============== MAIN MENU ===============");
        System.out.println("1. Create New Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Fund Transfer");
        System.out.println("5. View Account Details");
        System.out.println("6. View All Accounts");
        System.out.println("7. Mini Statement");
        System.out.println("8. Batch Create Accounts");
        System.out.println("9. Exit");
    }

    private static void createAccount() throws SQLException {
        System.out.println("\n========== CREATE NEW ACCOUNT ==========");

        String name = readNonEmpty("Enter account holder name: ");
        String email = readEmail();
        BigDecimal balance = readAmount("Enter initial deposit (0 allowed): ",
                true);
        String type = readAccountType();

        Account account = new Account(
                name, email, balance, type,
                Date.valueOf(LocalDate.now()));

        int accountId = ACCOUNT_DAO.createAccount(account);
        System.out.println("Account created successfully.");
        System.out.println("Your Account ID: " + accountId);
    }

    private static void deposit() throws SQLException {
        System.out.println("\n=============== DEPOSIT ===============");
        int accountId = readPositiveInt("Enter account ID: ");
        BigDecimal amount = readAmount("Enter deposit amount: ", false);

        ACCOUNT_DAO.deposit(accountId, amount);
        System.out.println("Amount deposited successfully.");
    }

    private static void withdraw()
            throws SQLException, InsufficientBalanceException {
        System.out.println("\n============== WITHDRAW ===============");
        int accountId = readPositiveInt("Enter account ID: ");
        BigDecimal amount = readAmount("Enter withdrawal amount: ", false);

        ACCOUNT_DAO.withdraw(accountId, amount);
        System.out.println("Withdrawal successful.");
    }

    private static void transfer()
            throws SQLException, InsufficientBalanceException {
        System.out.println("\n============= FUND TRANSFER ============");
        int fromId = readPositiveInt("Enter sender account ID: ");
        int toId = readPositiveInt("Enter receiver account ID: ");
        BigDecimal amount = readAmount("Enter transfer amount: ", false);

        ACCOUNT_DAO.transfer(fromId, toId, amount);
    }

    private static void viewAccount() throws SQLException {
        System.out.println("\n=========== ACCOUNT DETAILS ===========");
        int accountId = readPositiveInt("Enter account ID: ");
        ACCOUNT_DAO.viewAccount(accountId);
    }

    private static void miniStatement() throws SQLException {
        System.out.println("\n============= MINI STATEMENT ===========");
        int accountId = readPositiveInt("Enter account ID: ");
        TRANSACTION_DAO.miniStatement(accountId);
    }

    private static void batchCreateAccounts() throws SQLException {
        System.out.println("\n========== BATCH ACCOUNT CREATION ==========");
        int count = readPositiveInt("How many accounts do you want to create? ");

        if (count > 100) {
            throw new IllegalArgumentException(
                    "A maximum of 100 accounts can be created per batch.");
        }

        List<Account> accounts = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            System.out.println("\nAccount " + i);

            String name = readNonEmpty("Enter account holder name: ");
            String email = readEmail();
            BigDecimal balance = readAmount(
                    "Enter initial deposit (0 allowed): ", true);
            String type = readAccountType();

            accounts.add(new Account(
                    name, email, balance, type,
                    Date.valueOf(LocalDate.now())));
        }

        ACCOUNT_DAO.batchCreateAccounts(accounts);
    }

    private static String readNonEmpty(String prompt) {
        System.out.print(prompt);
        String value = SCANNER.nextLine().trim();

        if (value.isEmpty()) {
            throw new IllegalArgumentException("This field cannot be empty.");
        }
        return value;
    }

    private static String readEmail() {
        String email = readNonEmpty("Enter email: ");

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        return email;
    }

    private static String readAccountType() {
        String type = readNonEmpty("Enter account type (Savings/Current): ");

        if (type.equalsIgnoreCase("Savings")) {
            return "Savings";
        }
        if (type.equalsIgnoreCase("Current")) {
            return "Current";
        }

        throw new IllegalArgumentException(
                "Account type must be Savings or Current.");
    }

    private static BigDecimal readAmount(String prompt, boolean allowZero) {
        System.out.print(prompt);
        String value = SCANNER.nextLine().trim();

        try {
            BigDecimal amount = new BigDecimal(value);

            if (amount.scale() > 2 || amount.precision() > 12) {
                throw new IllegalArgumentException(
                        "Use at most two decimal places and stay within DECIMAL(12,2).");
            }

            int comparison = amount.compareTo(BigDecimal.ZERO);
            if (allowZero ? comparison < 0 : comparison <= 0) {
                throw new IllegalArgumentException(
                        allowZero
                                ? "Amount cannot be negative."
                                : "Amount must be greater than zero.");
            }

            return amount.setScale(2);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Enter a valid numeric amount, for example 2500 or 2500.50.");
        }
    }

    private static int readPositiveInt(String prompt) {
        int value = readInt(prompt);

        if (value <= 0) {
            throw new IllegalArgumentException("Value must be greater than zero.");
        }
        return value;
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        String value = SCANNER.nextLine().trim();

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid whole number.");
        }
    }

    private static void printSqlException(SQLException e) {
        System.out.println("\nDATABASE ERROR");
        System.out.println("Error Code : " + e.getErrorCode());
        System.out.println("SQL State  : " + e.getSQLState());
        System.out.println("Message    : " + e.getMessage());

        SQLException next = e.getNextException();
        while (next != null) {
            System.out.println("Additional SQL error: " + next.getMessage());
            next = next.getNextException();
        }
    }
}
