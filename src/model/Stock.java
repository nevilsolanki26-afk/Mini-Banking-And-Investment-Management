package model;

import java.io.Serializable;

// ============================================================
// OOP CONCEPT: ENCAPSULATION
// Stock represents a single equity from the market.
// All fields are private. The price can only be updated through
// updatePrice(), which also saves the previous price so the
// percentage change can be calculated — this business logic
// lives inside the class, not scattered across the UI or service.
//
// OOP CONCEPT: SERIALIZATION
// Implements Serializable so Stock objects can be included in
// the user data saved by DataManager if needed.
// ============================================================
public class Stock implements Serializable {

    private static final long serialVersionUID = 1L;

    // OOP CONCEPT: ENCAPSULATION — private fields
    private String symbol;
    private String name;
    private double price;
    private double previousPrice;  // used to calculate % change and colour coding
    private String sector;

    public Stock(String symbol, String name, double price, String sector) {
        this.symbol        = symbol;
        this.name          = name;
        this.price         = price;
        this.previousPrice = price;   // no change on first load
        this.sector        = sector;
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — controlled mutation
    // The only way to change price is through this method.
    // It automatically records previousPrice before updating,
    // so getChangePercent() always has accurate data.
    // ============================================================
    public void updatePrice(double newPrice) {
        this.previousPrice = this.price;
        this.price         = Math.max(1.0, newPrice);  // price never drops below ₹1
    }

    // OOP CONCEPT: ENCAPSULATION — derived values computed inside the class
    public double getChangePercent() {
        if (previousPrice == 0) return 0;
        return ((price - previousPrice) / previousPrice) * 100.0;
    }

    public boolean isPriceUp() {
        return price >= previousPrice;
    }

    // Read-only getters
    public String getSymbol()  { return symbol; }
    public String getName()    { return name; }
    public double getPrice()   { return price; }
    public String getSector()  { return sector; }
}