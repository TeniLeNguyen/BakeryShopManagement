
package com.bakery.bakerymanagementsystem;

import bus.AuthBUS;
import dao.postgres.PostgresUserDAO;
import dto.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    private final AuthBUS authBUS =
            new AuthBUS(new PostgresUserDAO());

    @FXML
    private void onSignInButtonClick() {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // 1. Check empty fields
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Please enter username and password.");
            return;
        }

        // 2. Authenticate through BUS and DAO
        User user = authBUS.login(username, password);

        if (user == null) {
            showAlert("Invalid username or password.");
            return;
        }

        // 3. Select GUI based on user role
        String screen = AuthBUS.isCustomer()
                ? "customer.fxml"
                : "manager-dashboard.fxml";

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(screen)
            );

            Scene scene = new Scene(loader.load());

            Stage loginStage = (Stage) usernameField.getScene().getWindow();

            Stage mainStage = new Stage();
            mainStage.setScene(scene);
            mainStage.setTitle(
                    AuthBUS.isCustomer()
                            ? "LVT Maison | Customer"
                            : "LVT Maison | Cashier"
            );
            mainStage.setMaximized(true);
            mainStage.show();

            loginStage.close();

        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            showAlert("Cannot open the selected screen.");
        }
    }

    private void showAlert(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Login");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
