package service;

import model.*;

// ============================================================
// OOP CONCEPT: ENCAPSULATION
// TradingService contains all the business logic for buying and
// selling stocks. The UI just calls buyStock() or sellStock() and
// gets back either null (success) or an error message string.
// All the rules — checking funds, updating the portfolio,
// recording transactions — are hidden inside these methods.
//
// OOP CONCEPT: COMPOSITION (Dependency Injection)
// TradingService depends on StockMarketService to look up live
// prices. Instead of creating it internally, it receives it
// through the constructor — this is called "dependency injection"
// and makes the service easy to test and reuse.
// ============================================================
public class TradingService {

    // OOP CONCEPT: COMPOSITION — TradingService uses StockMarketService
    private StockMarketService marketService;

    // OOP CONCEPT: CONSTRUCTOR — dependency injected at creation time
    public TradingService(StockMarketService marketService) {
        this.marketService = marketService;
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — all buy logic in one method
    // Rules enforced here:
    //   1. Stock must exist in the market
    //   2. Quantity must be positive
    //   3. TradingAccount must have sufficient funds (NOT SavingAccount)
    // Returns null on success, error message string on failure.
    // ============================================================
    public String buyStock(User user, String symbol, int quantity) {
        Stock stock = marketService.findStock(symbol);
        if (stock == null)   return "Stock symbol not found: " + symbol;
        if (quantity <= 0)   return "Quantity must be greater than 0.";

        double totalCost = stock.getPrice() * quantity;

        // OOP CONCEPT: POLYMORPHISM (via Inheritance)
        // user.getTradingAccount() returns a TradingAccount, which IS-AN Account.
        // withdraw() is defined in Account and called here through the reference.
        if (!user.getTradingAccount().withdraw(totalCost)) {
            return "Insufficient funds in Trading Account."
                    + "\n  Needed:    \u20b9" + String.format("%.2f", totalCost)
                    + "\n  Available: \u20b9" + String.format("%.2f",
                            user.getTradingAccount().getBalance());
        }

        // Update portfolio — delegates to Portfolio's own logic
        user.getPortfolio().addOrUpdate(stock.getSymbol(), stock.getName(),
                quantity, stock.getPrice());

        // Record transaction — immutable Transaction object created here
        user.addTransaction(new Transaction("BUY",
                "Bought " + quantity + " x " + symbol
                + " @ \u20b9" + String.format("%.2f", stock.getPrice()),
                totalCost));

        return null;  // null = success (consistent convention across all services)
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — all sell logic in one method
    // Rules enforced here:
    //   1. Stock must exist in the market
    //   2. User must own enough shares
    // Proceeds go back to TradingAccount (not Saving or Wallet).
    // Returns null on success, error message string on failure.
    // ============================================================
    public String sellStock(User user, String symbol, int quantity) {
        Stock stock = marketService.findStock(symbol);
        if (stock == null)  return "Stock symbol not found: " + symbol;
        if (quantity <= 0)  return "Quantity must be greater than 0.";

        Asset asset = user.getPortfolio().findAsset(symbol);
        if (asset == null || asset.getQuantity() < quantity) {
            return "You don't own enough shares of " + symbol + "."
                    + "\n  Owned: " + (asset == null ? 0 : asset.getQuantity());
        }

        double proceeds = stock.getPrice() * quantity;

        // Remove from portfolio first, then credit the account
        user.getPortfolio().removeShares(symbol, quantity);
        user.getTradingAccount().deposit(proceeds);

        user.addTransaction(new Transaction("SELL",
                "Sold " + quantity + " x " + symbol
                + " @ \u20b9" + String.format("%.2f", stock.getPrice()),
                proceeds));

        return null;  // success
    }
}