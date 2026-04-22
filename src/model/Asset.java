package model;

import java.io.Serializable;

// ============================================================
// OOP CONCEPT: ENCAPSULATION
// Asset represents one stock holding inside a user's portfolio.
// It tracks quantity and average buy price, and exposes methods
// to add/remove shares while keeping the average buy price
// calculation encapsulated — callers just call addShares() and
// the math happens automatically inside this class.
//
// OOP CONCEPT: SERIALIZATION
// Implements Serializable so Asset objects stored inside
// Portfolio can be persisted to disk by DataManager.
// ============================================================
public class Asset implements Serializable {

    private static final long serialVersionUID = 1L;

    // OOP CONCEPT: ENCAPSULATION — all fields private
    private String symbol;
    private String name;
    private int    quantity;
    private double avgBuyPrice;  // weighted average — recalculated on each new purchase

    public Asset(String symbol, String name, int quantity, double buyPrice) {
        this.symbol      = symbol;
        this.name        = name;
        this.quantity    = quantity;
        this.avgBuyPrice = buyPrice;
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — business logic inside the class
    // addShares() recalculates the weighted average buy price so
    // the Portfolio does not need to know the formula.
    // ============================================================
    public void addShares(int qty, double price) {
        double totalCost  = (avgBuyPrice * quantity) + (price * qty);
        this.quantity    += qty;
        this.avgBuyPrice  = totalCost / this.quantity;
    }

    // Returns false if the user tries to sell more than they own.
    public boolean removeShares(int qty) {
        if (qty > quantity) return false;
        this.quantity -= qty;
        return true;
    }

    // OOP CONCEPT: ENCAPSULATION — derived calculations kept inside the class
    public double getTotalCost() {
        return avgBuyPrice * quantity;
    }

    public double getCurrentValue(double currentPrice) {
        return currentPrice * quantity;
    }

    public double getProfitLoss(double currentPrice) {
        return getCurrentValue(currentPrice) - getTotalCost();
    }

    // Read-only getters
    public String getSymbol()      { return symbol; }
    public String getName()        { return name; }
    public int    getQuantity()    { return quantity; }
    public double getAvgBuyPrice() { return avgBuyPrice; }
}