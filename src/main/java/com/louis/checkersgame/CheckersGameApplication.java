
package com.louis.checkersgame;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.SwingUtilities;

@SpringBootApplication
public class CheckersGameApplication {

    public static void main(String[] args) {
        // MUST set this BEFORE anything GUI-related
        System.setProperty("java.awt.headless", "false");

        ConfigurableApplicationContext context = SpringApplication.run(CheckersGameApplication.class, args);

        // Get the UserService bean from Spring
        UserService userService = context.getBean(UserService.class);

        // Show login dialog on the Swing thread
        SwingUtilities.invokeLater(() -> {
            User loggedInUser = LoginDialog.showLoginDialog(userService);

            if (loggedInUser != null) {
                // User logged in successfully, start the game
                new CheckersGUI(loggedInUser, userService);
            } else {
                // User cancelled login, exit
                System.out.println("Login cancelled. Exiting...");
                System.exit(0);
            }
        });
    }
}
