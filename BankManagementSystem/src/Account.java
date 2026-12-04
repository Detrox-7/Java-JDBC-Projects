import java.math.BigDecimal;
import java.sql.Date;

/**
 * POJO representing a bank account.
 */
public class Account {

    private int accountId;
    private final String accountHolder;
    private final String email;
    private final BigDecimal balance;
    private final String accountType;
    private final Date createdDate;

    public Account(String accountHolder, String email,
                   BigDecimal balance, String accountType,
                   Date createdDate) {
        this.accountHolder = accountHolder;
        this.email = email;
        this.balance = balance;
        this.accountType = accountType;
        this.createdDate = createdDate;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getAccountType() {
        return accountType;
    }

    public Date getCreatedDate() {
        return createdDate;
    }
}
