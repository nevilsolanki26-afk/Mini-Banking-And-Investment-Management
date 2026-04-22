package model;

// ============================================================
// OOP CONCEPT: INHERITANCE
// SavingAccount extends Account, inheriting its balance field,
// deposit(), withdraw(), and getters without rewriting them.
// It represents the user's primary bank account — the only
// account that can receive external deposits/withdrawals and
// act as the hub for transfers to Trading and Wallet accounts.
// ============================================================
public class SavingAccount extends Account {

    private static final long serialVersionUID = 1L;

    // OOP CONCEPT: CONSTRUCTOR CHAINING (super())
    // Calls the parent constructor with the account type label.
    // No code duplication — balance initialisation happens in Account.
    public SavingAccount() {
        super("Saving");
    }

    // No extra fields or methods needed here.
    // All behaviour is inherited from Account (Abstraction + Inheritance).
}