package ui;

import model.*;
import service.*;
import utils.DataManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private User               user;
    private DataManager        dm;
    private StockMarketService marketService;
    private TradingService     tradingService;
    private LoanService        loanService;
    private PaymentService     paymentService;
    private JFrame             frame;

    private JLabel savingBalLbl, tradingBalLbl, walletBalLbl;

    // Portfolio table model — kept as field so the auto-refresh Timer can reach it
    private DefaultTableModel portfolioModel;
    private JLabel            portfolioSummaryLbl;

    private static final Color BG       = new Color(18, 26, 44);
    private static final Color PANEL_BG = new Color(24, 34, 56);
    private static final Color BLUE     = new Color(52, 120, 246);
    private static final Color GREEN    = new Color(34, 160, 80);
    private static final Color RED      = new Color(200, 50, 50);
    private static final Color ORANGE   = new Color(220, 140, 0);
    private static final Color TEXT     = Color.WHITE;
    private static final Color SUBTEXT  = new Color(170, 180, 200);

    public DashboardPanel(JFrame frame, User user, DataManager dm) {
        this.frame          = frame;
        this.user           = user;
        this.dm             = dm;
        this.marketService  = new StockMarketService();
        this.tradingService = new TradingService(marketService);
        this.loanService    = new LoanService();
        this.paymentService = new PaymentService();
        marketService.startPriceUpdates();
        buildUI();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // MAIN LAYOUT
    // ═══════════════════════════════════════════════════════════════════════
    private void buildUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG);
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTabs(),   BorderLayout.CENTER);
        startPortfolioAutoRefresh();
    }

    // ── TOP BAR ─────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(12, 18, 32));
        top.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel welcome = new JLabel("  " + user.getFullName());
        welcome.setForeground(new Color(90, 190, 255));
        welcome.setFont(new Font("Arial", Font.BOLD, 15));
        top.add(welcome, BorderLayout.WEST);

        JPanel balPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 24, 0));
        balPanel.setBackground(new Color(12, 18, 32));

        savingBalLbl  = balLabel();
        tradingBalLbl = balLabel();
        walletBalLbl  = balLabel();

        balPanel.add(savingBalLbl);
        balPanel.add(tradingBalLbl);
        balPanel.add(walletBalLbl);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(80, 30, 30));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 12));
        logoutBtn.addActionListener(e -> {
            marketService.stopPriceUpdates();
            frame.setContentPane(new LoginPanel(frame, dm));
            frame.revalidate();
        });
        balPanel.add(logoutBtn);

        top.add(balPanel, BorderLayout.EAST);
        refreshBalances();
        return top;
    }

    private JLabel balLabel() {
        JLabel l = new JLabel();
        l.setForeground(new Color(52, 210, 100));
        l.setFont(new Font("Arial", Font.BOLD, 13));
        return l;
    }

    private void refreshBalances() {
        savingBalLbl.setText(" \u20b9 Saving: "  + fmt(user.getSavingAccount().getBalance())  + "  ");
        tradingBalLbl.setText("\u20b9 Trading: " + fmt(user.getTradingAccount().getBalance()) + "  ");
        walletBalLbl.setText("\u20b9 Wallet: "   + fmt(user.getWalletAccount().getBalance())  + "  ");
    }

    // ── TABS ────────────────────────────────────────────────────────────────
    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG);
        tabs.setForeground(TEXT);
        tabs.setFont(new Font("Arial", Font.BOLD, 13));

        tabs.addTab("Market",       buildMarketTab());
        tabs.addTab("Portfolio",    buildPortfolioTab());
        tabs.addTab("Transfer",     buildTransferTab());
        tabs.addTab("Transactions", buildTransactionTab());
        tabs.addTab("Wallet (UPI)", buildWalletTab());
        tabs.addTab("Accounts",     buildAccountsTab());
        tabs.addTab("Apply Loan",   buildApplyLoanTab());
        tabs.addTab("My Loans",     buildMyLoansTab());

        return tabs;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 1. MARKET TAB
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildMarketTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"Symbol", "Name", "Price (\u20b9)", "Change %"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(new Color(28, 40, 64));
                setForeground(TEXT);
                if (col == 3 && v != null) {
                    try {
                        double d = Double.parseDouble(v.toString()
                                .replace("%", "").replace("+", ""));
                        setForeground(d >= 0 ? new Color(34, 200, 90) : new Color(230, 60, 60));
                    } catch (NumberFormatException ignore) {}
                }
                if (sel) setBackground(new Color(50, 70, 110));
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });

        fillMarketTable(model);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        // Trade controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controls.setBackground(PANEL_BG);
        controls.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BLUE, 1), " Trade ",
                0, 0, new Font("Arial", Font.BOLD, 12), BLUE));

        JTextField symFld     = mkSmallField("Symbol (e.g. TCS)");
        JTextField qtyFld     = mkSmallField("Qty");
        JButton    buyBtn     = mkBtn("Buy",             GREEN);
        JButton    sellBtn    = mkBtn("Sell",            RED);
        JButton    refreshBtn = mkBtn("Refresh Prices",  BLUE);

        controls.add(label("Symbol:")); controls.add(symFld);
        controls.add(label("Qty:"));    controls.add(qtyFld);
        controls.add(buyBtn);
        controls.add(sellBtn);
        controls.add(refreshBtn);
        p.add(controls, BorderLayout.SOUTH);

        buyBtn.addActionListener(e -> {
            String sym = symFld.getText().trim().toUpperCase();
            int qty = parseQty(qtyFld, p); if (qty < 0) return;
            String err = tradingService.buyStock(user, sym, qty);
            handleResult(err, "Bought " + qty + " x " + sym + " from Trading Account.", p);
            if (err == null) { dm.update(user); refreshBalances(); }
        });
        sellBtn.addActionListener(e -> {
            String sym = symFld.getText().trim().toUpperCase();
            int qty = parseQty(qtyFld, p); if (qty < 0) return;
            String err = tradingService.sellStock(user, sym, qty);
            handleResult(err, "Sold " + qty + " x " + sym + ". Proceeds \u2192 Trading Account.", p);
            if (err == null) { dm.update(user); refreshBalances(); }
        });
        refreshBtn.addActionListener(e -> { model.setRowCount(0); fillMarketTable(model); });

        // Auto-refresh market prices every 5 s
        new Timer(5000, e -> { model.setRowCount(0); fillMarketTable(model); }).start();

        return p;
    }

    private void fillMarketTable(DefaultTableModel model) {
        for (Stock s : marketService.getStocks()) {
            String chg = (s.getChangePercent() >= 0 ? "+" : "")
                    + String.format("%.2f", s.getChangePercent()) + "%";
            model.addRow(new Object[]{s.getSymbol(), s.getName(), fmt(s.getPrice()), chg});
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 2. PORTFOLIO TAB  (auto-refreshing — no manual refresh needed)
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildPortfolioTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"Symbol", "Name", "Qty", "Avg Buy (\u20b9)",
                         "Current (\u20b9)", "Value (\u20b9)", "P&L (\u20b9)"};
        portfolioModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(portfolioModel);
        styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(new Color(28, 40, 64));
                setForeground(TEXT);
                if (col == 6 && v != null) {
                    try {
                        double d = Double.parseDouble(v.toString());
                        setForeground(d >= 0 ? new Color(34, 200, 90) : new Color(230, 60, 60));
                    } catch (NumberFormatException ignore) {}
                }
                if (sel) setBackground(new Color(50, 70, 110));
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });

        fillPortfolioTable();
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        // Summary label at the bottom
        portfolioSummaryLbl = new JLabel();
        portfolioSummaryLbl.setForeground(new Color(100, 200, 255));
        portfolioSummaryLbl.setFont(new Font("Arial", Font.BOLD, 13));
        portfolioSummaryLbl.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        updatePortfolioSummary();
        p.add(portfolioSummaryLbl, BorderLayout.SOUTH);

        return p;
    }

    /** Repopulates the portfolio table from the current user data + live prices. */
    private void fillPortfolioTable() {
        portfolioModel.setRowCount(0);
        for (Asset a : user.getPortfolio().getAssets()) {
            Stock s         = marketService.findStock(a.getSymbol());
            double curPrice = (s != null) ? s.getPrice() : a.getAvgBuyPrice();
            double pl       = a.getProfitLoss(curPrice);
            portfolioModel.addRow(new Object[]{
                a.getSymbol(),
                a.getName(),
                a.getQuantity(),
                fmt(a.getAvgBuyPrice()),
                fmt(curPrice),
                fmt(a.getCurrentValue(curPrice)),
                fmt(pl)
            });
        }
    }

    private void updatePortfolioSummary() {
        double totalInvested = 0, totalValue = 0;
        for (Asset a : user.getPortfolio().getAssets()) {
            Stock s         = marketService.findStock(a.getSymbol());
            double curPrice = (s != null) ? s.getPrice() : a.getAvgBuyPrice();
            totalInvested  += a.getTotalCost();
            totalValue     += a.getCurrentValue(curPrice);
        }
        double pl = totalValue - totalInvested;
        String sign = pl >= 0 ? "+" : "";
        portfolioSummaryLbl.setText(
                "  Invested: \u20b9" + fmt(totalInvested)
                + "   Current Value: \u20b9" + fmt(totalValue)
                + "   Overall P&L: " + sign + fmt(pl));
    }

    /**
     * Starts a Swing Timer that auto-refreshes the portfolio table
     * every 5 seconds using the latest market prices — no manual refresh needed.
     */
    private void startPortfolioAutoRefresh() {
        Timer t = new Timer(5000, e -> {
            fillPortfolioTable();
            updatePortfolioSummary();
        });
        t.setInitialDelay(5000);
        t.start();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 3. TRANSFER TAB
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildTransferTab() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 12, 8, 12);
        g.fill   = GridBagConstraints.HORIZONTAL;

        sectionTitle(p, g, 0, "Transfer Money Between Accounts");

        String[] options = {
            "Saving \u2192 Trading",
            "Saving \u2192 Wallet",
            "Trading \u2192 Saving",
            "Wallet \u2192 Saving"
        };
        JComboBox<String> typeBox = mkCombo(options);
        JTextField amtFld = mkSmallField("Amount (\u20b9)");
        amtFld.setPreferredSize(new Dimension(200, 32));
        JButton transferBtn = mkBtn("Transfer", BLUE);

        g.gridx = 0; g.gridy = 1; g.gridwidth = 1; p.add(label("Transfer type:"), g);
        g.gridx = 1; p.add(typeBox, g);
        g.gridx = 0; g.gridy = 2; p.add(label("Amount (\u20b9):"), g);
        g.gridx = 1; p.add(amtFld, g);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; p.add(transferBtn, g);

        transferBtn.addActionListener(e -> {
            double amt = parseAmount(amtFld, p); if (amt < 0) return;
            int sel    = typeBox.getSelectedIndex();
            String err = null;
            switch (sel) {
                case 0:
                    if (!user.getSavingAccount().withdraw(amt))  err = insufficientMsg("Saving", user.getSavingAccount().getBalance());
                    else { user.getTradingAccount().deposit(amt); record("TRANSFER", "Saving \u2192 Trading", amt); }
                    break;
                case 1:
                    if (!user.getSavingAccount().withdraw(amt))  err = insufficientMsg("Saving", user.getSavingAccount().getBalance());
                    else { user.getWalletAccount().deposit(amt); record("TRANSFER", "Saving \u2192 Wallet", amt); }
                    break;
                case 2:
                    if (!user.getTradingAccount().withdraw(amt)) err = insufficientMsg("Trading", user.getTradingAccount().getBalance());
                    else { user.getSavingAccount().deposit(amt); record("TRANSFER", "Trading \u2192 Saving", amt); }
                    break;
                case 3:
                    if (!user.getWalletAccount().withdraw(amt))  err = insufficientMsg("Wallet", user.getWalletAccount().getBalance());
                    else { user.getSavingAccount().deposit(amt); record("TRANSFER", "Wallet \u2192 Saving", amt); }
                    break;
            }
            if (err != null) {
                JOptionPane.showMessageDialog(p, err, "Transfer Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                dm.update(user); refreshBalances(); amtFld.setText("");
                JOptionPane.showMessageDialog(p,
                        "\u20b9" + fmt(amt) + " transferred  (" + options[sel] + ")",
                        "Transfer Successful", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 4. TRANSACTIONS TAB
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildTransactionTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"Timestamp", "Type", "Description", "Amount (\u20b9)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        fillTxnTable(model, user.getTransactionHistory());

        JButton refreshBtn = mkBtn("Refresh", BLUE);
        refreshBtn.addActionListener(e -> { model.setRowCount(0); fillTxnTable(model, user.getTransactionHistory()); });

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.LEFT)); bot.setBackground(BG);
        bot.add(refreshBtn);
        p.add(bot, BorderLayout.SOUTH);
        return p;
    }

    private void fillTxnTable(DefaultTableModel model, List<Transaction> list) {
        for (int i = list.size() - 1; i >= 0; i--) {
            Transaction t = list.get(i);
            model.addRow(new Object[]{t.getTimestamp(), t.getType(), t.getDescription(), fmt(t.getAmount())});
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 5. WALLET TAB
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildWalletTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        form.setBackground(PANEL_BG);
        form.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ORANGE, 1), " UPI Payment ",
                0, 0, new Font("Arial", Font.BOLD, 12), ORANGE));

        JTextField recipFld = mkSmallField("Recipient UPI / Name");
        recipFld.setPreferredSize(new Dimension(180, 32));
        JTextField amtFld  = mkSmallField("Amount (\u20b9)");
        JButton sendBtn    = mkBtn("Send Money", ORANGE);

        form.add(label("To:")); form.add(recipFld);
        form.add(label("\u20b9")); form.add(amtFld);
        form.add(sendBtn);
        p.add(form, BorderLayout.NORTH);

        String[] cols = {"Timestamp", "Type", "Description", "Amount (\u20b9)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        fillTxnTable(model, user.getWalletAccount().getWalletHistory());
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        sendBtn.addActionListener(e -> {
            String recip = recipFld.getText().trim();
            double amt   = parseAmount(amtFld, p); if (amt < 0) return;
            String err   = paymentService.sendMoney(user, recip, amt);
            handleResult(err, "\u20b9" + fmt(amt) + " sent to " + recip + " via UPI.", p);
            if (err == null) {
                dm.update(user); refreshBalances();
                recipFld.setText(""); amtFld.setText("");
                model.setRowCount(0);
                fillTxnTable(model, user.getWalletAccount().getWalletHistory());
            }
        });
        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 6. ACCOUNTS TAB
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildAccountsTab() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 12, 8, 12);
        g.fill   = GridBagConstraints.HORIZONTAL;

        sectionTitle(p, g, 0, "Deposit & Withdraw");

        String[] accs = {"Saving Account", "Trading Account", "Wallet Account"};
        JComboBox<String> accBox = mkCombo(accs);
        JTextField amtFld = mkSmallField("Amount (\u20b9)");
        amtFld.setPreferredSize(new Dimension(200, 32));
        JButton depBtn  = mkBtn("Deposit",  GREEN);
        JButton withBtn = mkBtn("Withdraw", RED);

        g.gridx = 0; g.gridy = 1; g.gridwidth = 1; p.add(label("Account:"), g);
        g.gridx = 1; p.add(accBox, g);
        g.gridx = 0; g.gridy = 2; p.add(label("Amount (\u20b9):"), g);
        g.gridx = 1; p.add(amtFld, g);
        g.gridx = 0; g.gridy = 3; p.add(depBtn,  g);
        g.gridx = 1;              p.add(withBtn, g);

        depBtn.addActionListener(e -> {
            double amt = parseAmount(amtFld, p); if (amt < 0) return;
            Account acc = selectedAccount(accBox.getSelectedIndex());
            if (!acc.deposit(amt)) {
                JOptionPane.showMessageDialog(p, "Deposit failed.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            record("DEPOSIT", "Deposited to " + acc.getAccountType() + " Account", amt);
            dm.update(user); refreshBalances(); amtFld.setText("");
            JOptionPane.showMessageDialog(p, "\u20b9" + fmt(amt) + " deposited to " + acc.getAccountType() + ".");
        });

        withBtn.addActionListener(e -> {
            double amt = parseAmount(amtFld, p); if (amt < 0) return;
            Account acc = selectedAccount(accBox.getSelectedIndex());
            if (!acc.withdraw(amt)) {
                JOptionPane.showMessageDialog(p,
                        "Insufficient balance.\nAvailable: \u20b9" + fmt(acc.getBalance()),
                        "Withdrawal Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            record("WITHDRAW", "Withdrawn from " + acc.getAccountType() + " Account", amt);
            dm.update(user); refreshBalances(); amtFld.setText("");
            JOptionPane.showMessageDialog(p, "\u20b9" + fmt(amt) + " withdrawn from " + acc.getAccountType() + ".");
        });
        return p;
    }

    private Account selectedAccount(int idx) {
        switch (idx) {
            case 1:  return user.getTradingAccount();
            case 2:  return user.getWalletAccount();
            default: return user.getSavingAccount();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 7. APPLY LOAN TAB
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildApplyLoanTab() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 12, 8, 12);
        g.fill   = GridBagConstraints.HORIZONTAL;

        sectionTitle(p, g, 0, "Apply for a Loan");

        JTextField amtFld    = mkSmallField("Loan Amount (\u20b9)");
        amtFld.setPreferredSize(new Dimension(200, 32));
        JTextField tenureFld = mkSmallField("Tenure (months)");
        tenureFld.setPreferredSize(new Dimension(200, 32));
        JButton applyBtn     = mkBtn("Apply Loan", GREEN);

        g.gridx = 0; g.gridy = 1; g.gridwidth = 2;
        JLabel infoLbl = label("Your income: \u20b9" + fmt(user.getMonthlyIncome()) + " / month");
        p.add(infoLbl, g);

        g.gridy = 2; g.gridwidth = 1; p.add(label("Loan Amount (\u20b9):"), g);
        g.gridx = 1; p.add(amtFld, g);
        g.gridx = 0; g.gridy = 3; p.add(label("Tenure (months):"), g);
        g.gridx = 1; p.add(tenureFld, g);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; p.add(applyBtn, g);

        applyBtn.addActionListener(e -> {
            double amt = parseAmount(amtFld, p); if (amt < 0) return;
            int tenure;
            try {
                tenure = Integer.parseInt(tenureFld.getText().trim());
                if (tenure <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(p, "Enter a valid positive number for tenure.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String err = loanService.applyLoan(user, amt, tenure);
            if (err != null) {
                JOptionPane.showMessageDialog(p, err, "Loan Rejected", JOptionPane.WARNING_MESSAGE);
            } else {
                Loan loan = user.getLoans().get(user.getLoans().size() - 1);
                dm.update(user); refreshBalances();
                amtFld.setText(""); tenureFld.setText("");
                JOptionPane.showMessageDialog(p,
                        "Loan approved!\n"
                        + "ID: " + loan.getLoanId() + "\n"
                        + "Amount: \u20b9" + fmt(loan.getPrincipal()) + "\n"
                        + "Monthly EMI: \u20b9" + fmt(loan.getEmi()) + "\n"
                        + "\u20b9" + fmt(loan.getPrincipal()) + " added to Saving Account.",
                        "Loan Approved", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        return p;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 8. MY LOANS TAB
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildMyLoansTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"Loan ID", "Principal (\u20b9)", "EMI (\u20b9)",
                         "Paid", "Remaining", "Amount Left (\u20b9)", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        fillLoansTable(model);

        JButton payBtn     = mkBtn("Pay EMI for Selected", ORANGE);
        JButton refreshBtn = mkBtn("Refresh", BLUE);

        payBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(p, "Select a loan row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String loanId = (String) model.getValueAt(row, 0);
            Loan loan = findLoan(loanId);
            if (loan == null) return;

            String err = loanService.payEMI(user, loan);
            if (err != null) {
                JOptionPane.showMessageDialog(p, err, "EMI Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                dm.update(user); refreshBalances();
                model.setRowCount(0); fillLoansTable(model);
                JOptionPane.showMessageDialog(p,
                        "EMI of \u20b9" + fmt(loan.getEmi()) + " paid for " + loanId + ".\n"
                        + "Months paid: " + loan.getPaidMonths() + "/" + loan.getTenureMonths() + "\n"
                        + "Remaining: \u20b9" + fmt(loan.getRemainingAmount()),
                        "EMI Paid", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        refreshBtn.addActionListener(e -> { model.setRowCount(0); fillLoansTable(model); });

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.LEFT)); bot.setBackground(BG);
        bot.add(payBtn); bot.add(refreshBtn);
        p.add(bot, BorderLayout.SOUTH);
        return p;
    }

    private void fillLoansTable(DefaultTableModel model) {
        for (Loan l : user.getLoans()) {
            model.addRow(new Object[]{
                l.getLoanId(), fmt(l.getPrincipal()), fmt(l.getEmi()),
                l.getPaidMonths() + " mo", l.getRemainingMonths() + " mo",
                fmt(l.getRemainingAmount()),
                l.isFullyPaid() ? "Paid" : "Active"
            });
        }
    }

    private Loan findLoan(String id) {
        for (Loan l : user.getLoans())
            if (l.getLoanId().equals(id)) return l;
        return null;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // HELPERS
    // ═══════════════════════════════════════════════════════════════════════

    private void styleTable(JTable table) {
        table.setBackground(new Color(28, 40, 64));
        table.setForeground(TEXT);
        table.setGridColor(new Color(50, 65, 90));
        table.setRowHeight(26);
        table.getTableHeader().setBackground(new Color(12, 18, 32));
        table.getTableHeader().setForeground(new Color(90, 190, 255));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(50, 70, 110));
    }

    private JTextField mkSmallField(String tooltip) {
        JTextField f = new JTextField(10);
        f.setBackground(new Color(35, 50, 75));
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 100, 160), 1),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        f.setToolTipText(tooltip);
        return f;
    }

    private JComboBox<String> mkCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(new Color(35, 50, 75));
        cb.setForeground(TEXT);
        cb.setFont(new Font("Arial", Font.PLAIN, 13));
        return cb;
    }

    private JButton mkBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(TEXT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(SUBTEXT);
        l.setFont(new Font("Arial", Font.PLAIN, 13));
        return l;
    }

    private void sectionTitle(JPanel p, GridBagConstraints g, int row, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.BOLD, 16));
        lbl.setForeground(new Color(90, 190, 255));
        g.gridx = 0; g.gridy = row; g.gridwidth = 2;
        p.add(lbl, g);
        g.gridwidth = 1;
    }

    private String fmt(double d) { return String.format("%.2f", d); }

    private double parseAmount(JTextField fld, Component parent) {
        try {
            double v = Double.parseDouble(fld.getText().trim());
            if (v <= 0) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent,
                    "Enter a valid positive amount.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }

    private int parseQty(JTextField fld, Component parent) {
        try {
            int v = Integer.parseInt(fld.getText().trim());
            if (v <= 0) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent,
                    "Enter a valid positive quantity.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }

    private void handleResult(String err, String successMsg, Component parent) {
        if (err != null) JOptionPane.showMessageDialog(parent, err, "Failed", JOptionPane.ERROR_MESSAGE);
        else             JOptionPane.showMessageDialog(parent, successMsg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private String insufficientMsg(String account, double available) {
        return "Insufficient funds in " + account + " Account.\nAvailable: \u20b9" + fmt(available);
    }

    private void record(String type, String desc, double amount) {
        user.addTransaction(new Transaction(type, desc, amount));
    }
}