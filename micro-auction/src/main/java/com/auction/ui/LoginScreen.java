package com.auction.ui;

import com.auction.MainApp;
import com.auction.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class LoginScreen {

    public Pane build() {
        // ── Root split pane ──
        HBox root = new HBox();
        root.getStyleClass().add("root-bg");

        // Left panel — branding
        VBox left = buildBrandPanel();

        // Right panel — form
        StackPane right = buildFormPanel();

        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        left.setMaxWidth(Double.MAX_VALUE);
        right.setMaxWidth(Double.MAX_VALUE);

        root.getChildren().addAll(left, right);
        return root;
    }

    // ─────────────────────────────────────────────────────────
    //  Left branding side
    // ─────────────────────────────────────────────────────────
    private VBox buildBrandPanel() {
        VBox panel = new VBox(24);
        panel.getStyleClass().add("brand-panel");
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(60));

        Label logo = new Label("🎓");
        logo.setStyle("-fx-font-size: 72px;");

        Label title = new Label("Campus Auction");
        title.getStyleClass().add("brand-title");

        Label subtitle = new Label("Student Marketplace");
        subtitle.getStyleClass().add("brand-subtitle");

        Separator sep = new Separator();
        sep.setMaxWidth(120);
        sep.setStyle("-fx-background-color: rgba(255,255,255,0.3);");

        VBox features = new VBox(12);
        features.setAlignment(Pos.CENTER_LEFT);
        features.setMaxWidth(280);

        String[] feats = {
            "🏷️  List used items for auction",
            "💰  Bid on classmates' items",
            "⏱️  Live countdown timers",
            "🏆  Auto winner declaration",
            "🛡️  Anti-sniping protection"
        };
        for (String f : feats) {
            Label fl = new Label(f);
            fl.getStyleClass().add("feature-label");
        }
        for (String f : feats) {
            Label fl = new Label(f);
            fl.getStyleClass().add("feature-label");
            features.getChildren().add(fl);
        }

        Label hint = new Label("Use admin@college.edu / admin123  to explore admin features");
        hint.getStyleClass().add("hint-label");
        hint.setWrapText(true);
        hint.setMaxWidth(280);

        panel.getChildren().addAll(logo, title, subtitle, sep, features, hint);
        return panel;
    }

    // ─────────────────────────────────────────────────────────
    //  Right form side — toggles between Login / Register
    // ─────────────────────────────────────────────────────────
    private StackPane buildFormPanel() {
        StackPane stack = new StackPane();
        stack.getStyleClass().add("form-panel");
        stack.setAlignment(Pos.CENTER);

        VBox loginForm    = buildLoginForm(stack);
        VBox registerForm = buildRegisterForm(stack);

        registerForm.setVisible(false);
        registerForm.setManaged(false);

        stack.getChildren().addAll(loginForm, registerForm);
        return stack;
    }

    // ── Login Form ──
    private VBox buildLoginForm(StackPane stack) {
        VBox form = new VBox(18);
        form.setAlignment(Pos.CENTER);
        form.setMaxWidth(400);
        form.setPadding(new Insets(40));

        Label heading = new Label("Welcome Back");
        heading.getStyleClass().add("form-heading");

        Label subheading = new Label("Sign in to your student account");
        subheading.getStyleClass().add("form-subheading");

        TextField emailField = new TextField();
        emailField.setPromptText("College Email");
        emailField.getStyleClass().add("input-field");
        emailField.setText("arjun@college.edu");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        passField.getStyleClass().add("input-field");
        passField.setText("pass123");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);

        Button loginBtn = new Button("Sign In  →");
        loginBtn.getStyleClass().add("primary-btn");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        loginBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            String pass  = passField.getText().trim();
            User user = MainApp.service.login(email, pass);
            if (user == null) {
                errorLabel.setText("❌  Invalid email or password.");
                errorLabel.setVisible(true);
            } else {
                errorLabel.setVisible(false);
                navigateToDashboard(user);
            }
        });

        // Allow Enter key on password field
        passField.setOnAction(e -> loginBtn.fire());

        Separator sep = new Separator();
        Label switchLabel = new Label("Don't have an account?");
        switchLabel.getStyleClass().add("switch-label");

        Hyperlink switchLink = new Hyperlink("Create Account");
        switchLink.getStyleClass().add("switch-link");
        switchLink.setOnAction(e -> {
            stack.getChildren().get(0).setVisible(false);
            stack.getChildren().get(0).setManaged(false);
            stack.getChildren().get(1).setVisible(true);
            stack.getChildren().get(1).setManaged(true);
        });

        HBox switchRow = new HBox(6, switchLabel, switchLink);
        switchRow.setAlignment(Pos.CENTER);

        // Quick-login buttons
        Label quickLabel = new Label("Quick Login:");
        quickLabel.getStyleClass().add("switch-label");

        HBox quickBtns = new HBox(8);
        quickBtns.setAlignment(Pos.CENTER);
        String[][] quickUsers = {{"Admin", "admin@college.edu", "admin123"},
                                  {"Arjun", "arjun@college.edu", "pass123"},
                                  {"Priya", "priya@college.edu", "pass123"}};
        for (String[] qu : quickUsers) {
            Button qb = new Button(qu[0]);
            qb.getStyleClass().add("quick-btn");
            qb.setOnAction(e -> {
                emailField.setText(qu[1]);
                passField.setText(qu[2]);
                loginBtn.fire();
            });
            quickBtns.getChildren().add(qb);
        }

        form.getChildren().addAll(heading, subheading, emailField, passField,
                errorLabel, loginBtn, sep, switchRow,
                new Separator(), quickLabel, quickBtns);
        return form;
    }

    // ── Register Form ──
    private VBox buildRegisterForm(StackPane stack) {
        VBox form = new VBox(14);
        form.setAlignment(Pos.CENTER);
        form.setMaxWidth(400);
        form.setPadding(new Insets(40));

        Label heading = new Label("Create Account");
        heading.getStyleClass().add("form-heading");

        Label subheading = new Label("Join your campus auction community");
        subheading.getStyleClass().add("form-subheading");

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        nameField.getStyleClass().add("input-field");

        TextField emailField = new TextField();
        emailField.setPromptText("College Email (xxx@college.edu)");
        emailField.getStyleClass().add("input-field");

        ComboBox<String> deptBox = new ComboBox<>();
        deptBox.getItems().addAll("Computer Science", "Electronics", "Mechanical",
                "Civil", "Chemical", "Electrical", "Information Technology");
        deptBox.setPromptText("Select Department");
        deptBox.getStyleClass().add("input-field");
        deptBox.setMaxWidth(Double.MAX_VALUE);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password (min 6 chars)");
        passField.getStyleClass().add("input-field");

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm Password");
        confirmField.getStyleClass().add("input-field");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);

        Label successLabel = new Label();
        successLabel.getStyleClass().add("success-label");
        successLabel.setVisible(false);

        Button registerBtn = new Button("Create Account  →");
        registerBtn.getStyleClass().add("primary-btn");
        registerBtn.setMaxWidth(Double.MAX_VALUE);

        registerBtn.setOnAction(e -> {
            if (!passField.getText().equals(confirmField.getText())) {
                errorLabel.setText("❌  Passwords do not match.");
                errorLabel.setVisible(true);
                successLabel.setVisible(false);
                return;
            }
            String err = MainApp.service.register(
                nameField.getText().trim(),
                emailField.getText().trim(),
                passField.getText().trim(),
                deptBox.getValue() != null ? deptBox.getValue() : ""
            );
            if (err != null) {
                errorLabel.setText("❌  " + err);
                errorLabel.setVisible(true);
                successLabel.setVisible(false);
            } else {
                successLabel.setText("✅  Account created! Please sign in.");
                successLabel.setVisible(true);
                errorLabel.setVisible(false);
                nameField.clear(); emailField.clear();
                passField.clear(); confirmField.clear();
            }
        });

        Hyperlink backLink = new Hyperlink("← Back to Sign In");
        backLink.getStyleClass().add("switch-link");
        backLink.setOnAction(e -> {
            stack.getChildren().get(1).setVisible(false);
            stack.getChildren().get(1).setManaged(false);
            stack.getChildren().get(0).setVisible(true);
            stack.getChildren().get(0).setManaged(true);
        });

        form.getChildren().addAll(heading, subheading, nameField, emailField,
                deptBox, passField, confirmField,
                errorLabel, successLabel, registerBtn, backLink);
        return form;
    }

    private void navigateToDashboard(User user) {
        DashboardScreen dash = new DashboardScreen(user);
        MainApp.primaryStage.getScene().setRoot(dash.build());
    }
}
