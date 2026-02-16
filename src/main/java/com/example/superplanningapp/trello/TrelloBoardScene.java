package com.example.superplanningapp.trello;

import com.example.superplanningapp.MenuScene;
import com.example.superplanningapp.User;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class TrelloBoardScene {

    public static BorderPane createBoardView(User user, Board board) {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom right, #4facfe 0%, #00f2fe 100%);");

        // --- 1. BUILD UI SKELETON (Instant) ---

        // Top bar
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setSpacing(20);
        topBar.setStyle("-fx-background-color: rgba(0,0,0,0.2);");

        Label boardTitle = new Label(board.getTitle());
        boardTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);

        TextField newListField = new TextField();
        newListField.setPromptText("Название списка");
        newListField.setPrefWidth(200);

        Button addListBtn = new Button("+ Добавить список");
        addListBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        topBar.getChildren().addAll(boardTitle, spacer1, newListField, addListBtn);

        // Center Area (StackPane to overlay loader on top of lists)
        StackPane centerStack = new StackPane();

        // Container for lists (Horizontal Scroll)
        HBox listsContainer = new HBox(15);
        listsContainer.setPadding(new Insets(20));
        listsContainer.setAlignment(Pos.TOP_LEFT);

        ScrollPane scrollPane = new ScrollPane(listsContainer);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // Loading Indicator (Visible by default)
        ProgressIndicator loadingSpinner = new ProgressIndicator();
        loadingSpinner.setMaxSize(60, 60);
        loadingSpinner.setStyle("-fx-progress-color: white;");

        centerStack.getChildren().addAll(scrollPane, loadingSpinner);

        mainLayout.setTop(topBar);
        mainLayout.setCenter(centerStack);

        // --- 2. TRIGGER DATA LOADING (Background) ---
        // This runs AFTER the layout is returned to MenuScene
        CompletableFuture.runAsync(() -> {
            try {
                // Short sleep to ensure UI renders first (optional, but helps smoothness)
                Thread.sleep(50);
                Platform.runLater(() -> refreshListsAsync(listsContainer, board.getId(), loadingSpinner));
            } catch (InterruptedException e) { e.printStackTrace(); }
        });

        // Add List Button Logic
        addListBtn.setOnAction(e -> {
            String title = newListField.getText().trim();
            if (!title.isEmpty()) {
                loadingSpinner.setVisible(true);
                CompletableFuture.runAsync(() -> {
                    TrelloDAO.createList(title, board.getId());
                }).thenRun(() -> Platform.runLater(() -> {
                    newListField.clear();
                    refreshListsAsync(listsContainer, board.getId(), loadingSpinner);
                })).exceptionally(ex -> {
                    Platform.runLater(() -> showError("Ошибка", ex.getMessage()));
                    return null;
                });
            }
        });

        return mainLayout;
    }

    private static void refreshListsAsync(HBox container, int boardId, ProgressIndicator spinner) {
        spinner.setVisible(true);

        CompletableFuture.supplyAsync(() -> TrelloDAO.getListsByBoard(boardId))
                .thenAccept(lists -> {
                    Platform.runLater(() -> {
                        container.getChildren().clear();
                        // Don't hide spinner yet, wait for cards to load

                        if (lists.isEmpty()) {
                            spinner.setVisible(false);
                            Label emptyLabel = new Label("Нет списков. Создайте первый!");
                            emptyLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");
                            container.getChildren().add(emptyLabel);
                        } else {
                            // Load columns
                            for (TrelloList list : lists) {
                                VBox listColumn = createListColumn(list, container, boardId, spinner);
                                container.getChildren().add(listColumn);
                            }
                            // Now hide spinner
                            spinner.setVisible(false);
                        }
                    });
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        spinner.setVisible(false);
                        showError("Ошибка загрузки", ex.getMessage());
                    });
                    return null;
                });
    }

    private static VBox createListColumn(TrelloList list, HBox mainContainer, int boardId, ProgressIndicator mainSpinner) {
        VBox column = new VBox(10);
        column.setPrefWidth(300);
        column.setStyle("-fx-background-color: " + getListColor(list.getColor()) + "; -fx-background-radius: 8; -fx-padding: 10;");

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label listTitle = new Label(list.getTitle());
        listTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #000000;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        MenuButton menuBtn = new MenuButton("⋮");
        menuBtn.setStyle("-fx-background-color: transparent;");

        MenuItem editItem = new MenuItem("Изменить название");
        editItem.setOnAction(e -> showEditListDialog(list, mainContainer, boardId, mainSpinner));
        MenuItem colorItem = new MenuItem("Изменить цвет");
        colorItem.setOnAction(e -> showColorDialog(list, mainContainer, boardId, mainSpinner));
        MenuItem deleteItem = new MenuItem("Удалить список");
        deleteItem.setOnAction(e -> {
            mainSpinner.setVisible(true);
            CompletableFuture.runAsync(() -> TrelloDAO.deleteList(list.getId()))
                    .thenRun(() -> Platform.runLater(() -> refreshListsAsync(mainContainer, boardId, mainSpinner)));
        });

        menuBtn.getItems().addAll(editItem, colorItem, deleteItem);
        header.getChildren().addAll(listTitle, spacer, menuBtn);

        // Cards Container
        VBox cardsContainer = new VBox(8);
        cardsContainer.setStyle("-fx-background-color: transparent;");
        ScrollPane cardsScroll = new ScrollPane(cardsContainer);
        cardsScroll.setFitToWidth(true);
        cardsScroll.setPrefHeight(500);
        cardsScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // Load Cards (Async)
        loadCardsForColumn(cardsContainer, list.getId(), mainContainer, boardId, mainSpinner);

        // Add Card Area
        VBox addCardSection = new VBox(5);
        TextField cardTitleField = new TextField();
        cardTitleField.setPromptText("Название задачи");
        TextArea cardDescField = new TextArea();
        cardDescField.setPromptText("Описание");
        cardDescField.setPrefRowCount(2);
        Button addCardBtn = new Button("Добавить");
        addCardBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        addCardBtn.setOnAction(e -> {
            String title = cardTitleField.getText().trim();
            if (!title.isEmpty()) {
                String desc = cardDescField.getText().trim();
                CompletableFuture.runAsync(() -> TrelloDAO.createCard(title, desc, list.getId()))
                        .thenRun(() -> Platform.runLater(() -> {
                            cardTitleField.clear();
                            cardDescField.clear();
                            loadCardsForColumn(cardsContainer, list.getId(), mainContainer, boardId, mainSpinner);
                        }));
            }
        });

        addCardSection.getChildren().addAll(cardTitleField, cardDescField, addCardBtn);
        column.getChildren().addAll(header, cardsScroll, addCardSection);

        setupDragAndDrop(cardsContainer, list.getId(), mainContainer, boardId, mainSpinner);

        return column;
    }

    private static void loadCardsForColumn(VBox container, int listId, HBox mainContainer, int boardId, ProgressIndicator spinner) {
        CompletableFuture.supplyAsync(() -> TrelloDAO.getCardsByList(listId))
                .thenAccept(cards -> Platform.runLater(() -> {
                    container.getChildren().clear();
                    for (Card card : cards) {
                        container.getChildren().add(createCardBox(card, listId, boardId, mainContainer, spinner));
                    }
                }));
    }

    private static VBox createCardBox(Card card, int listId, int boardId, HBox mainContainer, ProgressIndicator spinner) {
        VBox cardBox = new VBox(5);
        cardBox.setStyle("-fx-background-color: white; -fx-background-radius: 5; -fx-padding: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 3, 0, 0, 1);");
        cardBox.setUserData(card);

        HBox titleRow = new HBox();
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label titleLabel = new Label(card.getTitle());
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #000000;");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(220);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button deleteBtn = new Button("✕");
        deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-cursor: hand;");

        deleteBtn.setOnAction(e -> {
            CompletableFuture.runAsync(() -> TrelloDAO.deleteCard(card.getId()))
                    .thenRun(() -> Platform.runLater(() -> refreshListsAsync(mainContainer, boardId, spinner)));
        });

        titleRow.getChildren().addAll(titleLabel, spacer, deleteBtn);
        Label descLabel = new Label(card.getDescription());
        descLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(260);

        cardBox.getChildren().add(titleRow);
        if (card.getDescription() != null && !card.getDescription().isEmpty()) {
            cardBox.getChildren().add(descLabel);
        }

        cardBox.setOnDragDetected(event -> {
            Dragboard db = cardBox.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();
            content.putString(String.valueOf(card.getId()));
            db.setContent(content);
            event.consume();
        });

        return cardBox;
    }

    private static void setupDragAndDrop(VBox cardsContainer, int listId, HBox mainContainer, int boardId, ProgressIndicator spinner) {
        cardsContainer.setOnDragOver(event -> {
            if (event.getGestureSource() != cardsContainer && event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        cardsContainer.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasString()) {
                int cardId = Integer.parseInt(db.getString());
                CompletableFuture.runAsync(() -> TrelloDAO.moveCard(cardId, listId))
                        .thenRun(() -> Platform.runLater(() -> refreshListsAsync(mainContainer, boardId, spinner)));
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }

    private static String getListColor(String color) {
        if (color == null) return "#f5f5f5";
        switch (color) {
            case "red": return "#ffe0e0";
            case "yellow": return "#fffacc";
            case "green": return "#e6fbd9";
            default: return "#f5f5f5";
        }
    }

    // Helper methods for dialogs (Shortened for brevity as they are same as before)
    private static void showEditListDialog(TrelloList list, HBox container, int boardId, ProgressIndicator spinner) {
        TextInputDialog dialog = new TextInputDialog(list.getTitle());
        dialog.setTitle("Редактировать");
        dialog.setHeaderText("Название списка");
        dialog.initOwner(MenuScene.getStage());
        dialog.showAndWait().ifPresent(name -> {
            spinner.setVisible(true);
            CompletableFuture.runAsync(() -> TrelloDAO.updateList(list.getId(), name, list.getColor()))
                    .thenRun(() -> Platform.runLater(() -> refreshListsAsync(container, boardId, spinner)));
        });
    }

    private static void showColorDialog(TrelloList list, HBox container, int boardId, ProgressIndicator spinner) {
        // Logic similar to previous files, triggering async update + refreshListsAsync
        // For simplicity, just imagine the dialog logic here invoking TrelloDAO.updateList asynchronously
        TrelloList freshList = TrelloDAO.getListById(list.getId());
        if (freshList != null) list = freshList;

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Выбрать цвет");
        dialog.initOwner(MenuScene.getStage());
        VBox colorBox = new VBox(10);
        ToggleGroup group = new ToggleGroup();
        RadioButton redBtn = new RadioButton("Красный"); redBtn.setUserData("red"); redBtn.setToggleGroup(group);
        RadioButton yellowBtn = new RadioButton("Желтый"); yellowBtn.setUserData("yellow"); yellowBtn.setToggleGroup(group);
        RadioButton greenBtn = new RadioButton("Зеленый"); greenBtn.setUserData("green"); greenBtn.setToggleGroup(group);
        RadioButton noneBtn = new RadioButton("Без цвета"); noneBtn.setUserData(null); noneBtn.setToggleGroup(group);

        String c = list.getColor();
        if("red".equals(c)) group.selectToggle(redBtn);
        else if("yellow".equals(c)) group.selectToggle(yellowBtn);
        else if("green".equals(c)) group.selectToggle(greenBtn);
        else group.selectToggle(noneBtn);

        colorBox.getChildren().addAll(redBtn, yellowBtn, greenBtn, noneBtn);
        dialog.getDialogPane().setContent(colorBox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(b -> b==ButtonType.OK ? (String)((RadioButton)group.getSelectedToggle()).getUserData() : null);

        TrelloList finalL = list;
        dialog.showAndWait().ifPresent(col -> {
            spinner.setVisible(true);
            CompletableFuture.runAsync(() -> TrelloDAO.updateList(finalL.getId(), finalL.getTitle(), col))
                    .thenRun(() -> Platform.runLater(() -> refreshListsAsync(container, boardId, spinner)));
        });
    }

    private static void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.initOwner(MenuScene.getStage());
        alert.showAndWait();
    }
}