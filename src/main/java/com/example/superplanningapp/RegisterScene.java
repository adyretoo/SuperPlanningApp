package com.example.superplanningapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class RegisterScene {

    public static Scene createRegisterScene(Stage stage) {
        // Используем общий стиль фона (синий градиент)
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #667eea 0%, #764ba2 100%);");

        // Белая карточка по центру
        VBox registerBox = new VBox(20);
        registerBox.setAlignment(Pos.CENTER);
        registerBox.setPadding(new Insets(40));
        registerBox.setMaxWidth(400);
        // Применяем стиль карточки из CommonStyle.css
        registerBox.getStyleClass().add("card-view");

        Label titleLabel = new Label("Создать аккаунт");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #172b4d;");

        // --- Поля ввода ---
        TextField usernameField = new TextField();
        usernameField.setPromptText("Имя пользователя");

        TextField emailField = new TextField();
        emailField.setPromptText("Email (example@mail.com)");

        // ПОЛЕ ТЕЛЕФОНА С МАСКОЙ
        TextField phoneField = new TextField();
        phoneField.setPromptText("+7 (___) ___-__-__");
        applyPhoneMask(phoneField); // <--- Вот магия маски

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль (мин. 6 символов)");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Повторите пароль");

        Button registerButton = new Button("Зарегистрироваться");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.getStyleClass().add("button"); // Стиль синей кнопки

        Label loginLink = new Label("Уже есть аккаунт? Войти");
        loginLink.setStyle("-fx-text-fill: #5e6c84; -fx-cursor: hand; -fx-font-size: 13px;");
        loginLink.setOnMouseClicked(e -> stage.setScene(LoginScene.createLoginScene(stage)));

        Label messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setStyle("-fx-font-size: 12px;");

        // ЛОГИКА
        registerButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = passwordField.getText();
            String confirmPass = confirmPasswordField.getText();

            messageLabel.setStyle("-fx-text-fill: #eb5a46;"); // Красный цвет ошибок

            // 1. Валидация полей
            if (username.isEmpty() || email.isEmpty() || phone.length() < 18 || password.isEmpty()) {
                messageLabel.setText("Заполните все поля корректно!");
                return;
            }

            // 2. Валидация Email (Regex)
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                messageLabel.setText("Неверный формат Email!");
                return;
            }

            // 3. Валидация паролей
            if (password.length() < 6) {
                messageLabel.setText("Пароль слишком короткий (мин. 6)!");
                return;
            }
            if (!password.equals(confirmPass)) {
                messageLabel.setText("Пароли не совпадают!");
                return;
            }

            // 4. Попытка регистрации
            if (UserDAO.registerUser(username, email, phone, password)) {
                messageLabel.setStyle("-fx-text-fill: #61bd4f;"); // Зеленый
                messageLabel.setText("Успешно! Входим...");

                // Авто-вход
                User newUser = UserDAO.loginUser(email, password);
                if (newUser != null) {
                    stage.setScene(MenuScene.createMenuScene(stage, newUser));
                }
            } else {
                messageLabel.setText("Пользователь с таким Email или телефоном уже существует.");
            }
        });

        registerBox.getChildren().addAll(
                titleLabel,
                new Label("Логин"), usernameField,
                new Label("Email"), emailField,
                new Label("Телефон"), phoneField,
                new Label("Пароль"), passwordField,
                new Label("Повтор пароля"), confirmPasswordField,
                messageLabel,
                registerButton, loginLink
        );

        root.getChildren().add(registerBox);

        Scene scene = new Scene(root, 1000, 700);
        // Подключаем наш ГЛАВНЫЙ стиль
        scene.getStylesheets().add(RegisterScene.class.getResource("/com/example/superplanningapp/styles/CommonStyle.css").toExternalForm());

        return scene;
    }

    // === МАГИЯ МАСКИ ТЕЛЕФОНА ===
    private static void applyPhoneMask(TextField textField) {
        textField.setText("+7 "); // Начальное значение

        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            // Если пользователь пытается стереть "+7 ", возвращаем обратно
            if (!newValue.startsWith("+7 ")) {
                textField.setText("+7 ");
                return;
            }

            // Очищаем от всего, кроме цифр
            String digits = newValue.replaceAll("[^\\d]", "");

            // Ограничиваем длину (11 цифр: 7 и 10 цифр номера)
            if (digits.length() > 11) {
                digits = digits.substring(0, 11);
            }

            // Форматируем
            StringBuilder formatted = new StringBuilder("+7 ");
            if (digits.length() > 1) {
                formatted.append("(").append(digits.substring(1, Math.min(digits.length(), 4)));
            }
            if (digits.length() >= 5) {
                formatted.append(") ").append(digits.substring(4, Math.min(digits.length(), 7)));
            }
            if (digits.length() >= 8) {
                formatted.append("-").append(digits.substring(7, Math.min(digits.length(), 9)));
            }
            if (digits.length() >= 10) {
                formatted.append("-").append(digits.substring(9, digits.length()));
            }

            // Чтобы не зациклиться, меняем текст только если он отличается
            if (!formatted.toString().equals(newValue)) {
                textField.setText(formatted.toString());
                textField.positionCaret(formatted.length()); // Курсор в конец
            }
        });
    }
}