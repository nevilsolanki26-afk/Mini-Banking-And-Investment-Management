package model;

// ============================================================
// OOP CONCEPT: INHERITANCE
// TradingAccount extends Account, reusing the same deposit()
// and withdraw() logic. It is the ONLY account used for buying
// and selling stocks (enforced in TradingService).
// Having a dedicated subclass makes the money-flow rules
// explicit and easy to enforce — if a method receives a
// TradingAccount parameter, the compiler guarantees the
// correct account type is being used.
// ============================================================
public class TradingAccount extends Account {

    private static final long serialVersionUID = 1L;

    // OOP CONCEPT: CONSTRUCTOR CHAINING (super())
    public TradingAccount() {
        super("Trading");
    }
}