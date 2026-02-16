package com.example.superplanningapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginScene {
    public static Scene createLoginScene(Stage stage) {
        BorderPane mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("login-background");

        VBox loginBox = new VBox(20);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(40));
        loginBox.setMaxWidth(450);
        loginBox.getStyleClass().add("login-box");

        Label titleLabel = new Label("SuperPlanningApp");
        titleLabel.getStyleClass().add("login-title");

        Label subtitleLabel = new Label("Добро пожаловать!");
        subtitleLabel.getStyleClass().add("login-subtitle");

        // --- ИЗМЕНЕНИЕ: Универсальное поле логина ---
        TextField loginField = new TextField();
        loginField.setPromptText("Имя пользователя"); // Обновили подсказку
        loginField.setPrefHeight(45);
        loginField.getStyleClass().add("input-field");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль");
        passwordField.setPrefHeight(45);
        passwordField.getStyleClass().add("input-field");

        Button loginButton = new Button("Войти");
        loginButton.setPrefWidth(350);
        loginButton.setPrefHeight(45);
        loginButton.getStyleClass().add("login-button");

        Button registerButton = new Button("Создать аккаунт");
        registerButton.setPrefWidth(350);
        registerButton.setPrefHeight(45);
        registerButton.getStyleClass().add("register-link-button");

        Label messageLabel = new Label();
        messageLabel.setWrapText(true); // Чтобы длинный текст ошибки переносился
        messageLabel.setAlignment(Pos.CENTER);

        loginButton.setOnAction(e -> {
            // Получаем данные из поля логина (это может быть email или телефон)
            String loginInput = loginField.getText().trim();
            String password = passwordField.getText();

            if (loginInput.isEmpty() || password.isEmpty()) {
                messageLabel.getStyleClass().setAll("error-message");
                messageLabel.setText("⚠ Заполните все поля!");
                return;
            }

            // Вызываем обновленный метод UserDAO
            User user = UserDAO.loginUser(loginInput, password);

            if (user != null) {
                // Вход успешен
                stage.setScene(MenuScene.createMenuScene(stage, user));
            } else {
                messageLabel.getStyleClass().setAll("error-message");
                // Сообщение теперь более универсальное
                messageLabel.setText("⚠ Неверный логин или пароль!");
            }
        });

        registerButton.setOnAction(e -> {
            stage.setScene(RegisterScene.createRegisterScene(stage));
        });

        // Добавляем loginField вместо emailField
        loginBox.getChildren().addAll(
                titleLabel, subtitleLabel,
                loginField, passwordField,
                loginButton, registerButton, messageLabel
        );

        StackPane centerPane = new StackPane(loginBox);
        centerPane.setPadding(new Insets(50));
        mainLayout.setCenter(centerPane);

        Scene scene = new Scene(mainLayout);

        // --- ИСПРАВЛЕНИЕ: Безопасная загрузка стилей ---
        // Путь должен начинаться со слэша /
        String cssPath = "/com/example/superplanningapp/styles/CommonStyle.css";

        java.net.URL cssUrl = LoginScene.class.getResource(cssPath);

        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            System.err.println("\n!!! ОШИБКА: Файл стилей не найден: " + cssPath);
            System.err.println("Убедитесь, что CommonStyle.css лежит в src/main/resources/com/example/superplanningapp/styles/\n");
        }

        // Удаляем старые подключения, если они там были
        // scene.getStylesheets().addAll(...) <--- ЭТО УДАЛИТЬ

        mainLayout.setOnMouseClicked(e -> mainLayout.requestFocus());

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ENTER) {
                loginButton.fire();
            }
        });

        return scene;
    }
}