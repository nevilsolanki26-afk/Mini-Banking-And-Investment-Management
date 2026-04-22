package service;

import model.*;

// ============================================================
// OOP CONCEPT: ENCAPSULATION
// PaymentService handles UPI/wallet payments. The rule — deduct
// from WalletAccount only, record in both wallet history and
// global history — is enforced here. The UI just calls
// sendMoney() and handles the result; it doesn't need to know
// which account type to debit or which histories to update.
// ============================================================
public class PaymentService {

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — all UPI payment rules in one method
    // Validations enforced:
    //   1. Recipient name cannot be blank
    //   2. Amount must be positive
    //   3. WalletAccount must have sufficient funds
    // On success, the transaction is recorded in BOTH:
    //   - WalletAccount's own UPI history (walletHistory)
    //   - User's global transaction history
    // Returns null on success, error message string on failure.
    // ============================================================
    public String sendMoney(User user, String recipient, double amount) {

        if (recipient == null || recipient.trim().isEmpty())
            return "Recipient cannot be empty.";

        if (amount <= 0)
            return "Amount must be greater than 0.";

        // OOP CONCEPT: POLYMORPHISM — withdraw() called through Account reference
        // WalletAccount IS-AN Account; withdraw() is inherited from Account.
        if (!user.getWalletAccount().withdraw(amount))
            return "Insufficient funds in Wallet."
                    + "\n  Required:  \u20b9" + String.format("%.2f", amount)
                    + "\n  Available: \u20b9"
                    + String.format("%.2f", user.getWalletAccount().getBalance());

        // OOP CONCEPT: ENCAPSULATION — Transaction is immutable once created
        Transaction t = new Transaction("UPI",
                "Sent \u20b9" + String.format("%.2f", amount)
                + " to " + recipient.trim(),
                amount);

        // OOP CONCEPT: ENCAPSULATION — WalletAccount manages its own history
        user.getWalletAccount().addWalletTransaction(t);

        // Also add to global history so it appears in the Transactions tab
        user.addTransaction(t);

        return null;  // success
    }
}