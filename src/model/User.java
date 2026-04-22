package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// ============================================================
// OOP CONCEPT: ENCAPSULATION
// User is the central model class. It groups all user-related
// data (accounts, portfolio, loans, transactions) into one
// object. All fields are private — nothing is accessed directly
// from outside.
//
// OOP CONCEPT: COMPOSITION
// User "has-a" SavingAccount, TradingAccount, WalletAccount,
// Portfolio, and Lists of Loan and Transaction.
// These are not inherited — they are owned as fields.
// This is composition: User is built FROM other objects.
//
// OOP CONCEPT: SERIALIZATION
// Implements Serializable so the entire User object tree
// (including all nested accounts, portfolio, loans) can be
// saved to and loaded from disk by DataManager.
// ============================================================
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    // OOP CONCEPT: ENCAPSULATION — all fields private
    private String username;
    private String password;
    private String fullName;
    private double monthlyIncome;

    // OOP CONCEPT: COMPOSITION — User owns these account objects
    private SavingAccount  savingAccount;
    private TradingAccount tradingAccount;
    private WalletAccount  walletAccount;

    // OOP CONCEPT: COMPOSITION — User owns the portfolio and history lists
    private Portfolio         portfolio;
    private List<Loan>        loans;
    private List<Transaction> transactionHistory;

    // ============================================================
    // OOP CONCEPT: CONSTRUCTOR
    // Fully initialises all composed objects in one place.
    // No field can be left uninitialised — prevents NullPointerException.
    // ============================================================
    public User(String username, String password, String fullName, double monthlyIncome) {
        this.username           = username;
        this.password           = password;
        this.fullName           = fullName;
        this.monthlyIncome      = monthlyIncome;
        // OOP CONCEPT: COMPOSITION — objects created inside constructor
        this.savingAccount      = new SavingAccount();
        this.tradingAccount     = new TradingAccount();
        this.walletAccount      = new WalletAccount();
        this.portfolio          = new Portfolio();
        this.loans              = new ArrayList<>();
        this.transactionHistory = new ArrayList<>();
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — public methods as controlled interface
    // Callers add records through these methods; they cannot swap
    // out the lists or modify them in unsupported ways.
    // ============================================================
    public void addTransaction(Transaction t) {
        transactionHistory.add(t);
    }

    public void addLoan(Loan loan) {
        loans.add(loan);
    }

    // OOP CONCEPT: ENCAPSULATION — read-only getters for all fields
    public String           getUsername()           { return username; }
    public String           getPassword()           { return password; }
    public String           getFullName()           { return fullName; }
    public double           getMonthlyIncome()      { return monthlyIncome; }
    public SavingAccount    getSavingAccount()      { return savingAccount; }
    public TradingAccount   getTradingAccount()     { return tradingAccount; }
    public WalletAccount    getWalletAccount()      { return walletAccount; }
    public Portfolio        getPortfolio()          { return portfolio; }
    public List<Loan>       getLoans()              { return loans; }
    public List<Transaction> getTransactionHistory(){ return transactionHistory; }
}