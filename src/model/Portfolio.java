package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// ============================================================
// OOP CONCEPT: ENCAPSULATION
// Portfolio manages a collection of Asset objects.
// The internal list is private — outside code cannot replace or
// directly modify it. All changes go through addOrUpdate() and
// removeShares(), which enforce the rules (e.g. averaging price,
// removing the asset when quantity hits zero).
//
// OOP CONCEPT: COMPOSITION
// Portfolio "has-a" list of Asset objects. This is composition:
// Portfolio owns and manages Assets as part of its state.
//
// OOP CONCEPT: SERIALIZATION
// Implements Serializable so the entire portfolio (including all
// Asset objects inside) can be saved to disk via DataManager.
// ============================================================
public class Portfolio implements Serializable {

    private static final long serialVersionUID = 1L;

    // OOP CONCEPT: ENCAPSULATION — private collection, no public setter
    private List<Asset> assets;

    public Portfolio() {
        // OOP CONCEPT: ENCAPSULATION — list initialised in constructor,
        // callers can never replace it with a null or different list.
        this.assets = new ArrayList<>();
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — all mutation through methods
    // addOrUpdate() either increases an existing holding (and
    // recalculates average price via Asset.addShares()) or creates
    // a new Asset entry. The caller does not need to know which.
    // ============================================================
    public void addOrUpdate(String symbol, String name, int qty, double price) {
        Asset existing = findAsset(symbol);
        if (existing != null) {
            existing.addShares(qty, price);    // OOP: delegates to Asset's own method
        } else {
            assets.add(new Asset(symbol, name, qty, price));
        }
    }

    // Removes shares; automatically deletes the Asset if quantity reaches zero.
    public boolean removeShares(String symbol, int qty) {
        Asset a = findAsset(symbol);
        if (a == null) return false;
        boolean ok = a.removeShares(qty);      // OOP: delegates to Asset's own method
        if (ok && a.getQuantity() == 0) assets.remove(a);
        return ok;
    }

    // OOP CONCEPT: ENCAPSULATION — search logic lives here, not in the caller
    public Asset findAsset(String symbol) {
        for (Asset a : assets) {
            if (a.getSymbol().equalsIgnoreCase(symbol)) return a;
        }
        return null;
    }

    // Read-only getter — returns the list but callers should not modify it directly
    public List<Asset> getAssets() {
        return assets;
    }
}