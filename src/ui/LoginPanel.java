package ui;

import utils.DataManager;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginPanel extends JPanel {

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JLabel         usernameError, passwordError, generalError;
    private JFrame         frame;
    private DataManager    dm;

    private static final Color BG        = new Color(18, 26, 44);
    private static final Color CARD      = new Color(24, 34, 58);
    private static final Color ERR_COLOR = new Color(255, 80, 80);
    private static final Color BORDER_DEF = new Color(60, 90, 140);
    private static final Color BORDER_ERR = new Color(220, 70, 70);

    public LoginPanel(JFrame frame, DataManager dm) {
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
        titleBar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel appName = new JLabel("\uD83C\uDFE6  Mini Banking & Trading");
        appName.setFont(new Font("Arial", Font.BOLD, 24));
        appName.setForeground(new Color(90, 190, 255));
        titleBar.add(appName);
        add(titleBar, BorderLayout.NORTH);

        // ── Card ──────────────────────────────────────────────────
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));

        GridBagConstraints g = new GridBagConstraints();
        g.fill    = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        int row   = 0;

        // ── Username field ────────────────────────────────────────
        g.gridx = 0; g.gridy = row++; g.insets = new Insets(0, 0, 4, 0);
        JLabel uLbl = new JLabel("Username");
        uLbl.setFont(new Font("Arial", Font.BOLD, 13));
        uLbl.setForeground(new Color(180, 200, 230));
        card.add(uLbl, g);

        usernameField = mkField();
        g.gridy = row++; g.insets = new Insets(0, 0, 0, 0);
        card.add(usernameField, g);

        usernameError = mkErrorLabel();
        g.gridy = row++; g.insets = new Insets(2, 2, 6, 0);
        card.add(usernameError, g);

        // ── Password field ────────────────────────────────────────
        g.gridy = row++; g.insets = new Insets(8, 0, 4, 0);
        JLabel pLbl = new JLabel("Password");
        pLbl.setFont(new Font("Arial", Font.BOLD, 13));
        pLbl.setForeground(new Color(180, 200, 230));
        card.add(pLbl, g);

        passwordField = mkPassField();
        g.gridy = row++; g.insets = new Insets(0, 0, 0, 0);
        card.add(passwordField, g);

        passwordError = mkErrorLabel();
        g.gridy = row++; g.insets = new Insets(2, 2, 6, 0);
        card.add(passwordError, g);

        // ── General error (wrong credentials) ─────────────────────
        generalError = mkErrorLabel();
        generalError.setHorizontalAlignment(SwingConstants.CENTER);
        g.gridy = row++; g.insets = new Insets(4, 0, 8, 0);
        card.add(generalError, g);

        // ── Login button ──────────────────────────────────────────
        JButton loginBtn = mkBtn("Login", new Color(0, 112, 240));
        g.gridy = row++; g.insets = new Insets(4, 0, 8, 0);
        card.add(loginBtn, g);

        // ── Divider ───────────────────────────────────────────────
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(50, 65, 95));
        g.gridy = row++; g.insets = new Insets(4, 0, 12, 0);
        card.add(sep, g);

        // ── Register link ─────────────────────────────────────────
        JLabel noAccount = new JLabel("Don't have an account?");
        noAccount.setFont(new Font("Arial", Font.PLAIN, 12));
        noAccount.setForeground(new Color(130, 148, 175));
        noAccount.setHorizontalAlignment(SwingConstants.CENTER);
        g.gridy = row++; g.insets = new Insets(0, 0, 4, 0);
        card.add(noAccount, g);

        JButton registerBtn = mkBtn("Register", new Color(34, 130, 70));
        g.gridy = row++; g.insets = new Insets(0, 0, 0, 0);
        card.add(registerBtn, g);

        // ── Center card on screen ─────────────────────────────────
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG);
        outer.add(card);
        add(outer, BorderLayout.CENTER);

        // ── Actions ───────────────────────────────────────────────
        loginBtn.addActionListener(this::doLogin);
        registerBtn.addActionListener(e -> openRegister());

        // Allow Enter key to submit
        usernameField.addActionListener(this::doLogin);
        passwordField.addActionListener(this::doLogin);

        // Clear field-specific errors as user types
        usernameField.getDocument().addDocumentListener(new ClearOnType(usernameError, usernameField));
        passwordField.getDocument().addDocumentListener(new ClearOnType(passwordError, passwordField));
    }

    // ── Login logic ───────────────────────────────────────────────

    private void doLogin(ActionEvent e) {
        clearAllErrors();

        String uname = usernameField.getText().trim();
        String pass  = new String(passwordField.getPassword());

        // Field-level empty checks — show error under the exact field
        boolean hasError = false;

        if (uname.isEmpty()) {
            showFieldError(usernameField, usernameError, "Username cannot be empty.");
            hasError = true;
        }

        if (pass.isEmpty()) {
            showFieldError(passwordField, passwordError, "Password cannot be empty.");
            hasError = true;
        }

        if (hasError) return;

        // Attempt login
        User user = dm.login(uname, pass);

        if (user == null) {
            // Determine which field is wrong by checking username existence via
            // a safe probe: try login with a sentinel password to see if user exists.
            // We avoid exposing DataManager internals by trying both patterns:
            User usernameCheck = dm.login(uname, "\u0000PROBE\u0000");
            if (usernameCheck == null) {
                // Username not found
                showFieldError(usernameField, usernameError,
                        "No account found with username \"" + uname + "\".");
            } else {
                // Username found but password wrong
                showFieldError(passwordField, passwordError,
                        "Incorrect password for this account.");
            }
        } else {
            // Success — open dashboard
            frame.setContentPane(new DashboardPanel(frame, user, dm));
            frame.revalidate();
        }
    }

    private void clearAllErrors() {
        hideError(usernameField, usernameError);
        hideError(passwordField, passwordError);
        generalError.setText("");
    }

    private void showFieldError(JTextField field, JLabel errorLabel, String message) {
        errorLabel.setText("  \u2717  " + message);
        errorLabel.setForeground(ERR_COLOR);
        errorLabel.setVisible(true);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_ERR, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    private void hideError(JTextField field, JLabel errorLabel) {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_DEF, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    private void openRegister() {
        frame.setContentPane(new RegisterPanel(frame, dm));
        frame.revalidate();
    }

    // ── UI helpers ────────────────────────────────────────────────

    private JTextField mkField() {
        JTextField f = new JTextField(24);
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
        JPasswordField f = new JPasswordField(24);
        f.setBackground(new Color(30, 42, 66));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Arial", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_DEF, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private JLabel mkErrorLabel() {
        JLabel l = new JLabel("");
        l.setFont(new Font("Arial", Font.PLAIN, 11));
        l.setForeground(ERR_COLOR);
        l.setVisible(false);
        return l;
    }

    private JButton mkBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setPreferredSize(new Dimension(280, 40));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── Helper DocumentListener to clear errors as user re-types ──

    private class ClearOnType implements javax.swing.event.DocumentListener {
        private final JLabel  errorLabel;
        private final JTextField field;

        ClearOnType(JLabel errorLabel, JTextField field) {
            this.errorLabel = errorLabel;
            this.field      = field;
        }

        public void insertUpdate(javax.swing.event.DocumentEvent e)  { clear(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e)  { clear(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { clear(); }

        private void clear() {
            hideError(field, errorLabel);
            generalError.setText("");
        }
    }
}