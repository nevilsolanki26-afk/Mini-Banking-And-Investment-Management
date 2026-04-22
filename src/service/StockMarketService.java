package service;

import model.Stock;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// ============================================================
// OOP CONCEPT: ENCAPSULATION
// StockMarketService owns and manages the list of all stocks.
// Outside classes cannot add, remove, or directly modify stocks —
// they can only read them through getStocks() and findStock().
//
// OOP CONCEPT: MULTITHREADING (supporting concept)
// A background Thread updates stock prices every 4 seconds,
// simulating a live market feed. The 'volatile' keyword ensures
// the running flag is read from main memory, not a CPU cache,
// so the thread stops reliably when stopPriceUpdates() is called.
// ============================================================
public class StockMarketService {

    // OOP CONCEPT: ENCAPSULATION — private fields
    private List<Stock> stocks;
    private Thread      priceThread;
    private volatile boolean running = false;  // volatile: safe cross-thread visibility
    private Random rand = new Random();

    // ============================================================
    // OOP CONCEPT: CONSTRUCTOR — initialises the market with 10 stocks
    // All stock data is set up here so the service is ready to use
    // as soon as it is created.
    // ============================================================
    public StockMarketService() {
        stocks = new ArrayList<>();
        stocks.add(new Stock("TCS",        "Tata Consultancy Svc", 3800.00, "IT"));
        stocks.add(new Stock("INFY",       "Infosys",              1550.00, "IT"));
        stocks.add(new Stock("RELIANCE",   "Reliance Industries",  2950.00, "Energy"));
        stocks.add(new Stock("HDFCBANK",   "HDFC Bank",            1700.00, "Banking"));
        stocks.add(new Stock("SBIN",       "State Bank of India",   820.00, "Banking"));
        stocks.add(new Stock("WIPRO",      "Wipro",                 450.00, "IT"));
        stocks.add(new Stock("BAJFINANCE", "Bajaj Finance",        7200.00, "Finance"));
        stocks.add(new Stock("ICICIBANK",  "ICICI Bank",           1100.00, "Banking"));
        stocks.add(new Stock("MARUTI",     "Maruti Suzuki",       12500.00, "Auto"));
        stocks.add(new Stock("LT",         "Larsen & Toubro",      3600.00, "Infra"));
    }

    // ============================================================
    // OOP CONCEPT: ENCAPSULATION — behaviour encapsulated in a method
    // The thread creation and loop logic is hidden here.
    // The caller just says "start" and "stop" — it does not need
    // to know how the simulation works internally.
    //
    // OOP CONCEPT: MULTITHREADING
    // setDaemon(true) means this thread will automatically stop
    // when the main application window closes — no manual cleanup needed.
    // ============================================================
    public void startPriceUpdates() {
        running = true;
        priceThread = new Thread(() -> {
            while (running) {
                try {
                    Thread.sleep(4000);  // wait 4 seconds between price updates
                    for (Stock s : stocks) {
                        // Random change between -2% and +2%
                        double changePercent = (rand.nextDouble() * 4.0) - 2.0;
                        s.updatePrice(s.getPrice() * (1 + changePercent / 100.0));
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();  // restore interrupted status
                }
            }
        });
        priceThread.setDaemon(true);  // dies automatically when app closes
        priceThread.start();
    }

    // Signals the price thread to stop on its next loop iteration.
    public void stopPriceUpdates() {
        running = false;
    }

    // OOP CONCEPT: ENCAPSULATION — read-only access to the stock list
    public List<Stock> getStocks() {
        return stocks;
    }

    // Searches by symbol (case-insensitive). Returns null if not found.
    public Stock findStock(String symbol) {
        for (Stock s : stocks) {
            if (s.getSymbol().equalsIgnoreCase(symbol)) return s;
        }
        return null;
    }
}