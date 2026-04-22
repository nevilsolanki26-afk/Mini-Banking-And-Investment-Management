package ui;

import utils.DataManager;
import model.User;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.function.Supplier;

public class RegisterPanel extends JPanel {

    private JTextField     nameField, usernameField, incomeField;
    private JPasswordField passwordField, confirmPassField;
    private JFrame         frame;
    private DataManager    dm;

    private JLabel nameStatus, usernameStatus, passwordStatus, confirmStatus, incomeStatus;
    private JButton registerBtn;

    private static final int MIN_USERNAME = 4;
    private static final int MAX_USERNAME = 20;
    private static final int MIN_PASSWORD = 8;

    private static final Color BG         = new Color(18, 26, 44);
    private static final Color CARD       = new Color(24, 34, 58);
    private static final Color OK_COLOR   = new Color(52, 199, 89);
    private static final Color ERR_COLOR  = new Color(255, 80, 80);
    private static final Color HINT_COLOR = new Color(130, 148, 175);
    private static final Color BORDER_DEF = new Color(60, 90, 140);
    private static final Color BORDER_OK  = new Color(52, 199, 89);
    private static final Color BORDER_ERR = new Color(220, 70, 70);

    public RegisterPanel(JFrame frame, DataManager dm) {
        this.frame = frame;
        this.dm    = dm;
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(BG);

        // ── Title bar ─────────────────────────────────────────────
        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titleBar.setBackground(new Color(12, 18, 34));
        titleBar.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));
        JLabel title = new JLabel("Create Your Account");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(new Color(90, 190, 255));
        titleBar.add(title);
        add(titleBar, BorderLayout.NORTH);

        // ── Form card ──────────────────────────────────────────────
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createEmptyBorder(26, 36, 26, 36));

        GridBagConstraints g = new GridBagConstraints();
        g.fill    = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        int row = 0;

        nameField        = mkField();
        usernameField    = mkField();
        passwordField    = mkPassField();
        confirmPassField = mkPassField();
        incomeField      = mkField();

        nameStatus    = mkStatus("Cannot be empty. At least 2 characters.");
        usernameStatus = mkStatus(
                MIN_USERNAME + "\u2013" + MAX_USERNAME
                + " chars \u00b7 letters, digits, underscore only \u00b7 must start with a letter.");
        passwordStatus = mkStatus(
                MIN_PASSWORD + "+ chars \u00b7 uppercase \u00b7 lowercase \u00b7 digit \u00b7 special character.");
        confirmStatus  = mkStatus("Must match the password above.");
        incomeStatus   = mkStatus("Positive number, e.g. 50000. Can be 0.");

        row = addRow(card, g, row, "Full Name",          nameField,        nameStatus);
        row = addRow(card, g, row, "Username",           usernameField,    usernameStatus);
        row = addRow(card, g, row, "Password",           passwordField,    passwordStatus);
        row = addRow(card, g, row, "Confirm Password",   confirmPassField, confirmStatus);
        row = addRow(card, g, row, "Monthly Income (\u20b9)", incomeField, incomeStatus);

        // Buttons
        g.gridx = 0; g.gridy = row; g.gridwidth = 2;
        g.insets = new Insets(18, 0, 6, 0);
        registerBtn = mkBtn("Create Account", new Color(34, 160, 80));
        registerBtn.setEnabled(false);
        registerBtn.setBackground(new Color(35, 70, 40));
        card.add(registerBtn, g);

        g.gridy = ++row;
        g.insets = new Insets(6, 0, 0, 0);
        JButton backBtn = mkBtn("Back to Login", new Color(50, 62, 90));
        card.add(backBtn, g);

        // Wrap in scroll pane so small windows still work
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG);
        outer.add(card);
        JScrollPane scroll = new JScrollPane(outer,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        add(scroll, BorderLayout.CENTER);

        // ── Wire live validation ───────────────────────────────────
        wire(nameField,        nameStatus,    this::validateName);
        wire(usernameField,    usernameStatus, this::validateUsername);
        wire(passwordField,    passwordStatus, this::validatePassword);
        wire(confirmPassField, confirmStatus,  this::validateConfirm);
        wire(incomeField,      incomeStatus,   this::validateIncome);

        registerBtn.addActionListener(e -> doRegister());
        backBtn.addActionListener(e -> goBack());
    }

    // ── Validators ────────────────────────────────────────────────
    // Return null = OK, return String = error message

    private String validateName() {
        String v = nameField.getText().trim();
        if (v.isEmpty())    return "Full name cannot be empty.";
        if (v.length() < 2) return "Name must be at least 2 characters.";
        return null;
    }

    private String validateUsername() {
        String v = usernameField.getText().trim();
        if (v.isEmpty())                        return "Username cannot be empty.";
        if (v.length() < MIN_USERNAME)          return "Too short \u2014 minimum " + MIN_USERNAME + " characters.";
        if (v.length() > MAX_USERNAME)          return "Too long \u2014 maximum " + MAX_USERNAME + " characters.";
        if (!v.matches("[a-zA-Z0-9_]+"))        return "Only letters, digits and underscores are allowed.";
        if (!Character.isLetter(v.charAt(0)))   return "Must start with a letter (not a digit or underscore).";
        return null;
    }

    private String validatePassword() {
        String v = new String(passwordField.getPassword());
        if (v.isEmpty())                          return "Password cannot be empty.";
        if (v.length() < MIN_PASSWORD)            return "Too short \u2014 minimum " + MIN_PASSWORD + " characters.";
        if (!v.matches(".*[A-Z].*"))              return "Must contain at least one uppercase letter (A\u2013Z).";
        if (!v.matches(".*[a-z].*"))              return "Must contain at least one lowercase letter (a\u2013z).";
        if (!v.matches(".*[0-9].*"))              return "Must contain at least one digit (0\u20139).";
        if (!v.matches(".*[^a-zA-Z0-9].*"))       return "Must contain at least one special character (!@#$% etc.).";
        return null;
    }

    private String validateConfirm() {
        String p1 = new String(passwordField.getPassword());
        String p2 = new String(confirmPassField.getPassword());
        if (p2.isEmpty())   return "Please confirm your password.";
        if (!p1.equals(p2)) return "Passwords do not match.";
        return null;
    }

    private String validateIncome() {
        String v = incomeField.getText().trim();
        if (v.isEmpty()) return "Income cannot be empty.";
        try {
            double d = Double.parseDouble(v);
            if (d < 0) return "Income cannot be negative.";
        } catch (NumberFormatException ex) {
            return "Enter a valid number (e.g. 50000).";
        }
        return null;
    }

    // ── Live wiring ───────────────────────────────────────────────

    private void wire(JTextField field, JLabel statusLabel, Supplier<String> validator) {
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { check(); }
            public void removeUpdate(DocumentEvent e)  { check(); }
            public void changedUpdate(DocumentEvent e) { check(); }

            private void check() {
                String err = validator.get();
                if (err == null) {
                    statusLabel.setText("  \u2713  Looks good");
                    statusLabel.setForeground(OK_COLOR);
                    field.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BORDER_OK, 1),
                            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
                } else {
                    statusLabel.setText("  \u2717  " + err);
                    statusLabel.setForeground(ERR_COLOR);
                    field.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BORDER_ERR, 1),
                            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
                }
                refreshRegisterButton();
            }
        };
        field.getDocument().addDocumentListener(dl);
    }

    private void refreshRegisterButton() {
        boolean allOk = validateName()     == null
                     && validateUsername() == null
                     && validatePassword() == null
                     && validateConfirm()  == null
                     && validateIncome()   == null;
        registerBtn.setEnabled(allOk);
        registerBtn.setBackground(allOk ? new Color(34, 160, 80) : new Color(35, 70, 40));
    }

    // ── Register action ───────────────────────────────────────────

    private void doRegister() {
        String name   = nameField.getText().trim();
        String uname  = usernameField.getText().trim();
        String pass   = new String(passwordField.getPassword());
        double income = Double.parseDouble(incomeField.getText().trim());

        User user = new User(uname, pass, name, income);
        if (!dm.register(user)) {
            usernameStatus.setText("  \u2717  Username \"" + uname + "\" is already taken. Choose another.");
            usernameStatus.setForeground(ERR_COLOR);
            usernameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_ERR, 1),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)));
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Account created successfully!\nYou can now log in.",
                "Welcome!", JOptionPane.INFORMATION_MESSAGE);
        goBack();
    }

    private void goBack() {
        frame.setContentPane(new LoginPanel(frame, dm));
        frame.revalidate();
    }

    // ── UI helpers ────────────────────────────────────────────────

    /** Adds label + field + status in three stacked rows; returns next row index. */
    private int addRow(JPanel p, GridBagConstraints g,
                       int row, String labelText,
                       JTextField field, JLabel status) {
        // Label
        g.gridx = 0; g.gridy = row; g.gridwidth = 2;
        g.insets = new Insets(10, 0, 3, 0);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        lbl.setForeground(new Color(180, 200, 230));
        p.add(lbl, g);

        // Field
        g.gridy = ++row;
        g.insets = new Insets(0, 0, 0, 0);
        p.add(field, g);

        // Status
        g.gridy = ++row;
        g.insets = new Insets(2, 2, 0, 0);
        p.add(status, g);

        return ++row;
    }

    private JTextField mkField() {
        JTextField f = new JTextField(26);
        f.setBackground(new Color(30, 42, 66));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Arial", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_DEF, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private JPasswordField mkPassField() {
        JPasswordField f = new JPasswordField(26);
        f.setBackground(new Color(30, 42, 66));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Arial", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_DEF, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private JLabel mkStatus(String hint) {
        JLabel l = new JLabel("    " + hint);
        l.setFont(new Font("Arial", Font.PLAIN, 11));
        l.setForeground(HINT_COLOR);
        return l;
    }

    private JButton mkBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setPreferredSize(new Dimension(320, 40));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}