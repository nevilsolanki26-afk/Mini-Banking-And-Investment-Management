package model;

import java.util.ArrayList;
import java.util.List;

// ============================================================
// OOP CONCEPT: INHERITANCE
// WalletAccount extends Account just like Saving and Trading,
// inheriting all balance management behaviour.
//
// OOP CONCEPT: EXTENDING PARENT BEHAVIOUR (Specialisation)
// Unlike the other two subclasses, WalletAccount adds an extra
// field (walletHistory) and an extra method (addWalletTransaction).
// This is classic inheritance-based specialisation: take the
// common parent behaviour and add something specific to this type.
// ============================================================
public class WalletAccount extends Account {

    private static final long serialVersionUID = 1L;

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION
    // walletHistory is private — only accessible through the getter
    // and the addWalletTransaction() method.
    // This keeps UPI transaction records separate from the global
    // transaction list stored in User.
    // ============================================================
    private List<Transaction> walletHistory;

    public WalletAccount() {
        super("Wallet");
        // OOP CONCEPT: ENCAPSULATION — initialised in constructor,
        // never exposed as a raw reference that callers can replace.
        this.walletHistory = new ArrayList<>();
    }

    // Adds a UPI-specific transaction to the wallet's own history.
    public void addWalletTransaction(Transaction t) {
        walletHistory.add(t);
    }

    // OOP CONCEPT: ENCAPSULATION — read-only getter returns the list
    public List<Transaction> getWalletHistory() {
        return walletHistory;
    }
}