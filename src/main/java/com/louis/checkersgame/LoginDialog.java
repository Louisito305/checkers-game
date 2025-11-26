package com.louis.checkersgame;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private User loggedInUser = null;
    private UserService userService;

    public LoginDialog(UserService userService) {
        this.userService = userService;

        setTitle("Checkers Game - Login");
        setModal(true); // Blocks other windows until this is closed
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(400, 250);
        setLocationRelativeTo(null); // Center on screen

        createUI();
    }

    private void createUI() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("Welcome to Checkers!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Username
        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        usernamePanel.add(new JLabel("Username:"));
        usernameField = new JTextField(20);
        usernamePanel.add(usernameField);
        mainPanel.add(usernamePanel);

        // Password
        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        passwordPanel.add(new JLabel("Password: "));
        passwordField = new JPasswordField(20);
        passwordPanel.add(passwordField);
        mainPanel.add(passwordPanel);

        mainPanel.add(Box.createVerticalStrut(20));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));

        loginButton = new JButton("Login");
        loginButton.addActionListener(e -> handleLogin());
        buttonPanel.add(loginButton);

        registerButton = new JButton("Register");
        registerButton.addActionListener(e -> handleRegister());
        buttonPanel.add(registerButton);

        mainPanel.add(buttonPanel);

        add(mainPanel);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Find user in database
        User user = userService.getUserByUsername(username);

        if (user == null) {
            JOptionPane.showMessageDialog(this,
                "User not found! Please register first.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check password (in a real app, you'd use encrypted passwords!)
        if (!user.getPassword().equals(password)) {
            JOptionPane.showMessageDialog(this,
                "Incorrect password!",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Success!
        loggedInUser = user;
        JOptionPane.showMessageDialog(this,
            "Welcome back, " + username + "!\n" +
            "Wins: " + user.getWins() + " | Losses: " + user.getLosses() + " | Games: " + user.getGamesPlayed(),
            "Login Successful",
            JOptionPane.INFORMATION_MESSAGE);
        dispose(); // Close the dialog
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (username.length() > 50) {
            JOptionPane.showMessageDialog(this,
                "Username must be 50 characters or less!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if username already exists
        User existingUser = userService.getUserByUsername(username);
        if (existingUser != null) {
            JOptionPane.showMessageDialog(this,
                "Username already taken! Please choose another.",
                "Registration Failed",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create new user
        try {
            loggedInUser = userService.createUser(username, password);
            JOptionPane.showMessageDialog(this,
                "Account created successfully!\nWelcome, " + username + "!",
                "Registration Successful",
                JOptionPane.INFORMATION_MESSAGE);
            dispose(); // Close the dialog
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error creating account: " + e.getMessage(),
                "Registration Failed",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }

    // Show the dialog and return the logged-in user (or null if cancelled)
    public static User showLoginDialog(UserService userService) {
        LoginDialog dialog = new LoginDialog(userService);
        dialog.setVisible(true);
        return dialog.getLoggedInUser();
    }
}