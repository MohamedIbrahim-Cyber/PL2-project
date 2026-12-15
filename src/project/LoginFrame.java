package src.project;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Login screen. It reads the users file, asks User.login() to check the email and
 * password, then opens the dashboard of the matching role.
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTextField emailField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame() {
        setTitle("PL2 Store - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 320);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("E-Commerce and Order Management System", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        title.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 8, 4, 8));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        g.gridy = 0;
        form.add(new JLabel("Email:"), g);
        g.gridx = 1;
        form.add(emailField, g);

        g.gridx = 0;
        g.gridy = 1;
        form.add(new JLabel("Password:"), g);
        g.gridx = 1;
        form.add(passwordField, g);

        add(form, BorderLayout.CENTER);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());

        JPanel south = new JPanel(new BorderLayout());
        south.add(loginButton, BorderLayout.NORTH);
        // The three accounts the program writes on its first run, so nobody has to guess
        JLabel hint = new JLabel("<html><div style='text-align:center;'>"
                + "Admin: admin@mail.com / admin123<br>"
                + "Employee: yassin@mail.com / emp123<br>"
                + "Customer: sara@mail.com / pass123</div></html>",
                SwingConstants.CENTER);
        hint.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 4, 10, 4));
        south.add(hint, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginButton);
    }

    private void attemptLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your email and password.",
                    "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<User> users = FileManager.loadUsers();
        for (User u : users) {
            if (u.login(email, password)) {
                Authorization.setCurrentUser(u);
                // each role opens its own dashboard through its own openDashboard()
                u.openDashboard();
                dispose();
                return;
            }
        }

        JOptionPane.showMessageDialog(this,
                "Wrong email or password.",
                "Login failed", JOptionPane.ERROR_MESSAGE);
    }
}
