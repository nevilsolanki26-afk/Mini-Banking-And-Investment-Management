package model;

import java.io.Serializable;

// ============================================================
// OOP CONCEPT: ABSTRACTION
// This is an abstract class — it cannot be instantiated on its own.
// It defines the common structure and behaviour shared by all account
// types (SavingAccount, TradingAccount, WalletAccount).
// Subclasses inherit this blueprint and add their own specifics.
// ============================================================

// OOP CONCEPT: SERIALIZATION (Java I/O)
// Implementing Serializable allows this object (and all subclasses)
// to be written to a file and read back by DataManager.
public abstract class Account implements Serializable {

    private static final long serialVersionUID = 1L;

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION
    // Fields are declared 'protected' — visible to subclasses but
    // NOT to unrelated classes. The only way outside classes can
    // read or change the balance is through the methods below.
    // ============================================================
    protected double balance;
    protected String accountType;

    // ============================================================
    // OOP CONCEPT: CONSTRUCTOR REUSE (Inheritance support)
    // All three subclasses call super(accountType) to reuse this
    // constructor instead of duplicating the initialisation code.
    // ============================================================
    public Account(String accountType) {
        this.balance     = 0.0;
        this.accountType = accountType;
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — controlled mutation
    // These are the ONLY ways to change the balance.
    // The guard conditions enforce business rules (no negative
    // deposits, no overdrafts) in one central place.
    // ============================================================
    public boolean deposit(double amount) {
        if (amount <= 0) return false;           // reject invalid input
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > balance) return false;  // prevent overdraft
        balance -= amount;
        return true;
    }

    // OOP CONCEPT: ENCAPSULATION — read-only getters
    public double getBalance()     { return balance; }
    public String getAccountType() { return accountType; }

    @Override
    public String toString() {
        return accountType + " Account: \u20b9" + String.format("%.2f", balance);
    }
}