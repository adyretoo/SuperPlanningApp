package com.example.superplanningapp;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.kordamp.bootstrapfx.BootstrapFX;

public class ChatScene {

    public static BorderPane createChatView(User user) {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom right, #6a11cb 0%, #2575fc 100%);");

        Label headerLabel = new Label("AI Помощник");
        headerLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 1);");
        BorderPane.setAlignment(headerLabel, Pos.CENTER);
        BorderPane.setMargin(headerLabel, new Insets(20, 0, 0, 0));
        mainLayout.setTop(headerLabel);

        TextArea chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setStyle("-fx-font-size: 14px;");
        chatArea.appendText("🤖 Gemini: Привет, " + user.getUsername() + "! Я готов помочь тебе спланировать день. Спрашивай!\n\n");

        TextField inputField = new TextField();
        inputField.setPromptText("Например: Как лучше спланировать утро?");
        inputField.getStyleClass().add("text-field");
        inputField.setPrefHeight(45);

        Button sendButton = new Button("Отправить");
        sendButton.getStyleClass().addAll("button");
        sendButton.setPrefHeight(45);
        sendButton.setPrefWidth(100);

        HBox inputBox = new HBox(10, inputField, sendButton);
        inputBox.setAlignment(Pos.CENTER);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        VBox contentBox = new VBox(15, chatArea, inputBox);
        contentBox.setPadding(new Insets(20));
        contentBox.setMaxWidth(700);
        contentBox.setMaxHeight(500);
        contentBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 0);");
        VBox.setVgrow(chatArea, Priority.ALWAYS);

        StackPane centerPane = new StackPane(contentBox);
        centerPane.setPadding(new Insets(20));
        mainLayout.setCenter(centerPane);

        sendButton.setOnAction(e -> {
            String question = inputField.getText().trim();
            if (question.isEmpty()) return;

            chatArea.appendText("Вы: " + question + "\n");
            inputField.clear();
            inputField.setDisable(true);
            sendButton.setDisable(true);
            chatArea.appendText("⏳ AI думает...\n");

            AIService.askAI(question).thenAccept(answer -> {
                Platform.runLater(() -> {
                    chatArea.appendText("🤖 Gemini: " + answer + "\n\n");
                    chatArea.setScrollTop(Double.MAX_VALUE);
                    inputField.setDisable(false);
                    sendButton.setDisable(false);
                    inputField.requestFocus();
                });
            });
        });

        inputField.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ENTER) sendButton.fire();
        });

        return mainLayout;
    }
}