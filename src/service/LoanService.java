package service;

import model.*;

// ============================================================
// OOP CONCEPT: ENCAPSULATION
// LoanService encapsulates the bank's loan approval rules and
// EMI payment logic. The UI does not need to know the minimum
// income threshold, the multiplier formula, or the interest rate —
// it just calls applyLoan() and payEMI() and handles the result.
//
// OOP CONCEPT: STATIC CONSTANTS
// MIN_INCOME and MAX_LOAN_MULTIPLIER are static final fields —
// they belong to the class (not instances) and cannot change.
// Centralising them here means changing the bank's policy
// requires editing one line in one file.
// ============================================================
public class LoanService {

    // OOP CONCEPT: ENCAPSULATION — business rules as named constants
    private static final double MIN_INCOME           = 15000.0;
    private static final double MAX_LOAN_MULTIPLIER  = 60.0;   // max loan = 60x monthly income
    private static final double ANNUAL_INTEREST_RATE = 12.0;   // 12% p.a. for all loans

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — approval logic hidden in one method
    // All three rejection conditions are checked here:
    //   1. Income below minimum threshold
    //   2. Loan amount above 60x monthly income
    //   3. Invalid amount or tenure
    // If approved, the loan amount is deposited into SavingAccount
    // and a Transaction record is created automatically.
    // Returns null on approval, error message string on rejection.
    // ============================================================
    public String applyLoan(User user, double amount, int tenureMonths) {

        double income = user.getMonthlyIncome();

        // Validation checks — fail fast with specific messages
        if (income < MIN_INCOME)
            return "Loan rejected: Monthly income must be at least \u20b9"
                    + String.format("%.2f", MIN_INCOME) + ".";

        if (amount <= 0)
            return "Loan amount must be greater than 0.";

        if (tenureMonths <= 0)
            return "Tenure must be at least 1 month.";

        if (amount > income * MAX_LOAN_MULTIPLIER)
            return "Loan rejected: Maximum allowed amount is \u20b9"
                    + String.format("%.2f", income * MAX_LOAN_MULTIPLIER)
                    + " (" + (int) MAX_LOAN_MULTIPLIER + "x your monthly income).";

        // OOP CONCEPT: ENCAPSULATION — Loan object calculates its own EMI
        Loan loan = new Loan(amount, ANNUAL_INTEREST_RATE, tenureMonths);
        user.addLoan(loan);

        // Disburse loan amount into Saving Account
        // OOP CONCEPT: POLYMORPHISM — deposit() called through Account reference
        user.getSavingAccount().deposit(amount);

        user.addTransaction(new Transaction("LOAN",
                loan.getLoanId() + " approved — disbursed to Saving Account", amount));

        return null;  // null = approved
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — EMI payment logic in one method
    // Deducts from SavingAccount, updates the Loan object's state,
    // and records the transaction. Returns error string on failure.
    // ============================================================
    public String payEMI(User user, Loan loan) {

        if (loan.isFullyPaid())
            return loan.getLoanId() + " is already fully paid.";

        double emi = loan.getEmi();

        // OOP CONCEPT: POLYMORPHISM — withdraw() called through Account reference
        if (!user.getSavingAccount().withdraw(emi))
            return "Insufficient funds in Saving Account."
                    + "\n  Required:  \u20b9" + String.format("%.2f", emi)
                    + "\n  Available: \u20b9"
                    + String.format("%.2f", user.getSavingAccount().getBalance());

        // OOP CONCEPT: ENCAPSULATION — Loan updates its own state
        loan.payEMI();

        user.addTransaction(new Transaction("EMI",
                "EMI paid for " + loan.getLoanId()
                + "  |  Month " + loan.getPaidMonths() + "/" + loan.getTenureMonths(),
                emi));

        return null;  // success
    }
}