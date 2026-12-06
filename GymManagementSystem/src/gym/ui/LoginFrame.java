package gym.ui;

import gym.model.Role;
import gym.service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import java.util.Optional;
import java.util.function.Consumer;

/** Login window. On success it closes itself and hands the user's role to the caller. */
public class LoginFrame extends JFrame {

    public LoginFrame(AuthService authService, Consumer<Role> onLoginSuccess) {
        super("Gym Management System - Login");

        JTextField usernameField = new JTextField(16);
        JPasswordField passwordField = new JPasswordField(16);
        JLabel messageLabel = new JLabel(" ");
        messageLabel.setForeground(new Color(0xB00020));
        JButton loginButton = new JButton("Login");

        ActionListener attemptLogin = e -> {
            Optional<Role> role = authService.login(usernameField.getText(), new String(passwordField.getPassword()));
            if (role.isPresent()) {
                dispose();
                onLoginSuccess.accept(role.get());
            } else {
                messageLabel.setText("Invalid username or password.");
                passwordField.setText("");
            }
        };
        loginButton.addActionListener(attemptLogin);
        passwordField.addActionListener(attemptLogin); // pressing Enter also logs in

        JLabel title = new JLabel("Gym Management System", JLabel.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JPanel form = new JPanel(new GridBagLayout());
        FormUtil.addRow(form, 0, "Username:", usernameField);
        FormUtil.addRow(form, 1, "Password:", passwordField);

        JLabel hint = new JLabel("<html><center>Demo accounts:<br>admin / admin123 &nbsp;|&nbsp; trainer / trainer123</center></html>", JLabel.CENTER);
        hint.setForeground(Color.GRAY);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(messageLabel, BorderLayout.NORTH);
        bottom.add(loginButton, BorderLayout.CENTER);
        bottom.add(hint, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        content.add(title, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        setContentPane(content);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }
}
