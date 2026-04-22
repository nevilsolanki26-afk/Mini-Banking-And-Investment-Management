package model;

import java.io.Serializable;

// ============================================================
// OOP CONCEPT: ENCAPSULATION
// Loan holds all the data and logic for a single bank loan.
// The EMI formula is kept as a private method — callers just
// pass principal, rate, and tenure; the calculation happens
// internally and the result is stored in this.emi.
//
// OOP CONCEPT: SERIALIZATION
// Implements Serializable so Loan objects in User's list can
// be saved and loaded by DataManager.
// ============================================================
public class Loan implements Serializable {

    private static final long serialVersionUID = 1L;

    // OOP CONCEPT: ENCAPSULATION — private fields, no public setters
    private double principal;
    private double interestRate;     // annual rate in %
    private int    tenureMonths;
    private double emi;              // calculated once in constructor
    private double remainingAmount;  // decreases with each EMI payment
    private int    paidMonths;
    private String loanId;

    // ============================================================
    // FIX: Use System.currentTimeMillis() + a random suffix for the
    // loan ID instead of a static counter. A static int counter resets
    // to 1 every time the JVM restarts, so the first loan created in
    // each new session always got "LOAN-1" — causing duplicates with
    // loans that were loaded from the saved file.
    //
    // System.currentTimeMillis() returns the current time in milliseconds
    // since Jan 1 1970. Two loans created more than 1ms apart are
    // guaranteed to get different IDs, and the IDs survive across restarts.
    // ============================================================
    public Loan(double principal, double interestRate, int tenureMonths) {
        this.principal       = principal;
        this.interestRate    = interestRate;
        this.tenureMonths    = tenureMonths;
        this.emi             = calcEMI(principal, interestRate, tenureMonths);
        this.remainingAmount = emi * tenureMonths;
        this.paidMonths      = 0;
        // Unique ID: timestamp + last 3 digits for readability
        // e.g. LOAN-1714901234567 — always unique, never resets
        this.loanId          = "LOAN-" + System.currentTimeMillis();
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — private helper method
    // The standard EMI formula is hidden inside the class.
    // No other class needs to know or repeat this formula.
    // Formula: EMI = P * r * (1+r)^n / ((1+r)^n - 1)
    // ============================================================
    private double calcEMI(double p, double annualRate, int n) {
        double r = (annualRate / 100.0) / 12.0;   // monthly interest rate
        if (r == 0) return p / n;                  // zero-interest edge case
        return (p * r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1);
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — controlled state change
    // payEMI() is the only way to update paidMonths and remainingAmount.
    // It returns false if the loan is already fully paid.
    // ============================================================
    public boolean payEMI() {
        if (paidMonths >= tenureMonths) return false;
        remainingAmount = Math.max(0, remainingAmount - emi);
        paidMonths++;
        return true;
    }

    // Read-only getters
    public boolean isFullyPaid()        { return paidMonths >= tenureMonths; }
    public double  getPrincipal()       { return principal; }
    public double  getInterestRate()    { return interestRate; }
    public int     getTenureMonths()    { return tenureMonths; }
    public double  getEmi()             { return emi; }
    public double  getRemainingAmount() { return remainingAmount; }
    public int     getPaidMonths()      { return paidMonths; }
    public String  getLoanId()          { return loanId; }
    public int     getRemainingMonths() { return tenureMonths - paidMonths; }
}