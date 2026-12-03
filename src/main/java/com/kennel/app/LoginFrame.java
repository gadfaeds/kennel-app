package com.kennel.app;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;

/** Login window. If the login is correct it opens the main window. */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        super("Kennel - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton loginButton = new JButton("Log in");
        loginButton.addActionListener(e -> onLogin());
        getRootPane().setDefaultButton(loginButton);   // pressing Enter clicks the button

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(loginButton);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void onLogin() {
        try {
            LoggedUser user = authService.login(usernameField.getText(),
                    new String(passwordField.getPassword()));
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Wrong username or password, or the account is disabled.",
                        "Login failed", JOptionPane.WARNING_MESSAGE);
                passwordField.setText("");
                return;
            }
            new MainFrame(user).setVisible(true);
            dispose();   // close the login window
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
