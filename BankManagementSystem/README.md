# Bank Account Management System using JDBC

A console-based Java application demonstrating JDBC with MySQL.

## Features

1. Create a bank account
2. Deposit money
3. Withdraw money with an insufficient-balance check
4. Transfer money atomically using `setAutoCommit(false)`, `commit()` and `rollback()`
5. View one account
6. View all accounts using `ResultSetMetaData`
7. Display the five most recent transactions
8. Create multiple accounts using JDBC batch processing (`addBatch()` / `executeBatch()`)
9. Bonus: update a balance using an updatable `ResultSet`

## Technologies

- Java 17 or later
- MySQL 8.x
- JDBC
- MySQL Connector/J

## Project structure

```text
BankManagementSystem/
├── src/
│   ├── Account.java
│   ├── AccountDAO.java
│   ├── BankApp.java
│   ├── DBConnection.java
│   ├── InsufficientBalanceException.java
│   └── TransactionDAO.java
├── lib/
│   └── mysql-connector-j.jar  (add this driver yourself)
├── schema.sql
└── README.md
```

## Step 1: Create the database

1. Start MySQL Server.
2. Open MySQL Workbench.
3. Open `schema.sql`.
4. Execute the complete script.

The script creates the `bankdb` database and the `accounts` and `transactions` tables.

## Step 2: Download the JDBC driver

Download MySQL Connector/J from:

https://dev.mysql.com/downloads/connector/j/

Choose the platform-independent ZIP archive, extract it, and copy the
`mysql-connector-j-<version>.jar` file into the project's `lib` folder.
You may rename it to `mysql-connector-j.jar`.

The driver JAR is not included in this ZIP because it is a separately
distributed dependency.

## Step 3: Configure the database connection

Open `src/DBConnection.java` and change:

```java
private static final String USER = "root";
private static final String PASSWORD = "your_password";
```

Set `PASSWORD` to your actual MySQL password. Change the URL, username,
or port too if your MySQL installation uses different settings.

## Step 4: Open in VS Code

1. Open VS Code.
2. Select **File > Open Folder**.
3. Select the `BankManagementSystem` folder.
4. Open **Terminal > New Terminal**.

Make sure the Java JDK is installed and `java` and `javac` are available
from the terminal.

## Step 5: Compile (Windows PowerShell)

Run this command from the project root:

```powershell
javac -cp "lib\mysql-connector-j.jar" -d out src\*.java
```

## Step 6: Run (Windows PowerShell)

```powershell
java -cp "out;lib\mysql-connector-j.jar" BankApp
```

### macOS / Linux

Compile:

```bash
javac -cp "lib/mysql-connector-j.jar" -d out src/*.java
```

Run:

```bash
java -cp "out:lib/mysql-connector-j.jar" BankApp
```

## Sample console menu

```text
==========================================
       BANK ACCOUNT MANAGEMENT SYSTEM
==========================================

=============== MAIN MENU ===============
1. Create New Account
2. Deposit Money
3. Withdraw Money
4. Fund Transfer
5. View Account Details
6. View All Accounts
7. Mini Statement
8. Batch Create Accounts
9. Exit
Enter your choice:
```

## JDBC concepts demonstrated

| JDBC concept | Implementation |
|---|---|
| DriverManager / Connection | `DBConnection.java` |
| PreparedStatement | All DAO database operations |
| ResultSet | Account details and mini statement |
| ResultSetMetaData | View all accounts |
| Transactions | Deposit, withdrawal, account creation and transfer |
| Commit / Rollback | Transactional DAO methods |
| Batch processing | `batchCreateAccounts()` |
| Updatable ResultSet | `updateBalanceUsingResultSet()` |
| SQLException details | Main menu error handling |
| BigDecimal | Monetary values |
| SQL Date | Account creation date |
| DAO pattern | `AccountDAO` and `TransactionDAO` |

## Important notes

- Account creation records a CREDIT transaction when the initial deposit is
  greater than zero.
- Batch creation records initial-deposit transactions in the same database
  transaction as the account inserts.
- Fund transfer updates both balances and inserts both transaction records
  before committing. A failure triggers rollback.
- Normal deposits and withdrawals should be used for balance changes.
  The updatable ResultSet method is included only to demonstrate the JDBC
  feature and does not add a transaction-history entry.
- This is an educational project, not production banking software.
