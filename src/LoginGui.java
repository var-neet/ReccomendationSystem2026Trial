import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;

public class LoginGui extends JPanel {

    private Gui mainController;

    // UPGRADE: Use JComponents instead of old AWT components
    private JLabel enterUser, enterPass;
    private JTextField username;
    private JPasswordField pass;
    private JButton create, sign;

    public LoginGui(Gui controller) {
        this.mainController = controller;

        this.setLayout(new GridBagLayout());
        this.setBackground(new Color(255, 247, 159));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        enterUser = new JLabel("Enter your username:");
        enterUser.setFont(new Font("SansSerif", Font.BOLD, 16));
        enterUser.setForeground(new Color(143, 0, 85));

        username = new JTextField(15);

        enterPass = new JLabel("Enter your password:");
        enterPass.setFont(new Font("SansSerif", Font.BOLD, 16));
        enterPass.setForeground(new Color(143, 0, 85));

        pass = new JPasswordField(15);

        sign = new JButton("Sign In");
        create = new JButton("Create Account");

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        this.add(enterUser, gbc);

        gbc.gridy = 1;
        this.add(username, gbc);

        gbc.gridy = 2;
        this.add(enterPass, gbc);

        gbc.gridy = 3;
        this.add(pass, gbc);

        // Put buttons side-by-side on row 4
        gbc.gridwidth = 1;
        gbc.gridy = 4; gbc.gridx = 0;
        this.add(sign, gbc);

        gbc.gridx = 1;
        this.add(create, gbc);

        sign.addActionListener(e -> handleLogin());
        create.addActionListener(e -> handleCreateAccount());
    }

    private void handleLogin() {
        String inputUsername = username.getText().trim();
        String inputPassword = new String(pass.getPassword());

        if (inputUsername.isEmpty() || inputPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        // Check if user exists in the customer list
        int userIndex = mainController.customerNames.indexOf(inputUsername);
        if (userIndex != -1) {
            // User found - set logged-in user index and switch to dashboard
            mainController.loggedInUserIndex = userIndex;
            username.setText("");
            pass.setText("");
            mainController.changeScreen("DASHBOARD_SCREEN");
        } else {
            JOptionPane.showMessageDialog(this, "Username not found. Please create an account or try again.");
        }
    }

    private void handleCreateAccount() {
        String inputUsername = username.getText().trim();
        String inputPassword = new String(pass.getPassword());

        if (inputUsername.isEmpty() || inputPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        // Check if username already exists
        if (mainController.customerNames.contains(inputUsername)) {
            JOptionPane.showMessageDialog(this, "Username already exists. Please choose a different one.");
            return;
        }

        try {
            // Add new user to the system
            Storage storage = new Storage();
            storage.addNewUser(inputUsername);

            // Add to the GUI's customer list
            mainController.customerNames.add(inputUsername);
            ArrayList<Integer> newRatings = new ArrayList<>();
            for (int i = 0; i < mainController.masterBookList.size(); i++) {
                newRatings.add(0);
            }
            mainController.ratingsGrid.add(newRatings);

            JOptionPane.showMessageDialog(this, "Account created successfully! Please log in.");
            username.setText("");
            pass.setText("");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error creating account: " + e.getMessage());
        }
    }
}