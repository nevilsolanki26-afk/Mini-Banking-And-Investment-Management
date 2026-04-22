package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ============================================================
// OOP CONCEPT: ENCAPSULATION
// Transaction is a plain data-holder class (also called a
// "value object"). All fields are private and set only through
// the constructor — there are no setters, making every
// Transaction object immutable after creation.
// This prevents accidental modification of historical records.
//
// OOP CONCEPT: SERIALIZATION
// Implements Serializable so Transaction objects inside User's
// lists can be persisted to disk by DataManager.
// ============================================================
public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;

    // OOP CONCEPT: ENCAPSULATION — all fields private, no setters
    private String type;         // e.g. BUY, SELL, TRANSFER, DEPOSIT, LOAN, EMI, UPI
    private String description;  // human-readable detail
    private double amount;
    private String timestamp;    // auto-stamped at creation time

    // OOP CONCEPT: CONSTRUCTOR
    // All four fields are set at object creation. Once created,
    // the record cannot be altered — enforcing data integrity.
    public Transaction(String type, String description, double amount) {
        this.type        = type;
        this.description = description;
        this.amount      = amount;
        // Timestamp is generated automatically — caller cannot tamper with it.
        this.timestamp   = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    // OOP CONCEPT: ENCAPSULATION — read-only getters
    public String getType()        { return type; }
    public String getDescription() { return description; }
    public double getAmount()      { return amount; }
    public String getTimestamp()   { return timestamp; }

    @Override
    public String toString() {
        return timestamp + " | " + type + " | " + description
                + " | \u20b9" + String.format("%.2f", amount);
    }
}