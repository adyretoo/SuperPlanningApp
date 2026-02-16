package com.example.superplanningapp;

import com.example.superplanningapp.habits.HabitTrackerScene;
import com.example.superplanningapp.trello.TrelloHomeScene;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.kordamp.bootstrapfx.BootstrapFX;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MenuScene {

    private static StackPane rootStack;
    private static BorderPane mainContentLayout;
    private static VBox sidebar;
    private static boolean isExpanded = false;

    private static final double WIDTH_COLLAPSED = 70;
    private static final double WIDTH_EXPANDED = 260;
    private static final String SIDEBAR_STYLE = "-fx-background-color: #202c33; -fx-border-color: #374045; -fx-border-width: 0 1 0 0;";
    private static final String BTN_DEFAULT = "-fx-background-color: transparent; -fx-text-fill: #aebac1; -fx-font-size: 14px; -fx-alignment: CENTER_LEFT; -fx-cursor: hand; -fx-padding: 12 15;";
    private static final String BTN_ACTIVE = "-fx-background-color: #2a3942; -fx-text-fill: #00a884; -fx-font-size: 14px; -fx-alignment: CENTER_LEFT; -fx-cursor: hand; -fx-padding: 12 15; -fx-border-color: #00a884; -fx-border-width: 0 0 0 4;";

    private static List<MenuButtonData> menuButtons = new ArrayList<>();
    private static Stage currentStage;
    private static User currentUser;

    public static Scene createMenuScene(Stage stage, User user) {
        currentStage = stage;
        currentUser = user;
        menuButtons.clear();

        rootStack = new StackPane();
        rootStack.setStyle("-fx-background-color: #f0f2f5;");

        mainContentLayout = new BorderPane();
        mainContentLayout.setStyle("-fx-background-color: #f0f2f5;");

        createSidebar();
        mainContentLayout.setLeft(sidebar);

        // Показываем приветствие
        showWelcomePage();

        rootStack.getChildren().add(mainContentLayout);

        Scene scene = new Scene(rootStack, 1400, 900);
        try { scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet()); } catch (Exception e) {}

        return scene;
    }

    // === ГЛАВНЫЙ МЕТОД ДЛЯ СМЕНЫ ЭКРАНОВ ===
    public static void setContent(Node view) {
        mainContentLayout.setCenter(view);
    }

    public static Stage getStage() {
        return currentStage;
    }

    private static void showWelcomePage() {
        VBox welcomeBox = new VBox(20);
        welcomeBox.setAlignment(Pos.CENTER);
        welcomeBox.setStyle("-fx-background-color: #f0f2f5;");

        Label hello = new Label("Добро пожаловать, " + currentUser.getDisplayName() + "!");
        hello.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #111b21;");

        Label sub = new Label("Выберите раздел в меню слева, чтобы начать работу.");
        sub.setStyle("-fx-font-size: 16px; -fx-text-fill: #54656f;");

        for(MenuButtonData d : menuButtons) if(d.button!=null) d.button.setStyle(BTN_DEFAULT);

        welcomeBox.getChildren().addAll(hello, sub);
        mainContentLayout.setCenter(welcomeBox);
    }

    private static void toggleSidebar() {
        isExpanded = !isExpanded;
        updateSidebarVisuals();
    }

    private static void updateSidebarVisuals() {
        if (sidebar == null) return;
        if (isExpanded) {
            sidebar.setPrefWidth(WIDTH_EXPANDED);
            for (MenuButtonData data : menuButtons) {
                if (data.button != null) {
                    data.button.setText("   " + data.text);
                    data.button.setAlignment(Pos.CENTER_LEFT);
                }
                if (data.isProfile && data.nameLabel != null) data.nameLabel.setVisible(true);
            }
        } else {
            sidebar.setPrefWidth(WIDTH_COLLAPSED);
            for (MenuButtonData data : menuButtons) {
                if (data.button != null) {
                    data.button.setText("");
                    data.button.setGraphic(data.iconLabel);
                    data.button.setAlignment(Pos.CENTER);
                }
                if (data.isProfile && data.nameLabel != null) data.nameLabel.setVisible(false);
            }
        }
    }

    private static void createSidebar() {
        sidebar = new VBox(10);
        sidebar.setPadding(new Insets(15, 10, 15, 10));
        sidebar.setStyle(SIDEBAR_STYLE);
        sidebar.setPrefWidth(WIDTH_COLLAPSED);

        Button burgerBtn = new Button("☰");
        burgerBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #aebac1; -fx-font-size: 20px; -fx-cursor: hand;");
        burgerBtn.setMaxWidth(Double.MAX_VALUE);
        burgerBtn.setOnAction(e -> toggleSidebar());

        VBox profileBox = new VBox(8);
        profileBox.setAlignment(Pos.CENTER);
        profileBox.setPadding(new Insets(10, 0, 10, 0));
        profileBox.setStyle("-fx-cursor: hand;");
        profileBox.setOnMouseClicked(e -> showProfileOverlay());

        Label avatar = new Label(getUserInitial());
        avatar.setStyle("-fx-background-color: #00a884; -fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold; -fx-alignment: center; -fx-background-radius: 50; -fx-min-width: 45; -fx-min-height: 45;");

        if (currentUser.getAvatarPath() != null) {
            try {
                Image img = new Image(currentUser.getAvatarPath());
                ImageView imgView = new ImageView(img);
                imgView.setFitWidth(45); imgView.setFitHeight(45);
                Circle clip = new Circle(22.5, 22.5, 22.5);
                imgView.setClip(clip);
                avatar.setGraphic(imgView);
                avatar.setText("");
            } catch (Exception e) {}
        }

        Label nameLabel = new Label(currentUser.getDisplayName());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");
        nameLabel.setVisible(false);

        profileBox.getChildren().addAll(avatar, nameLabel);
        MenuButtonData profileData = new MenuButtonData(null, "", "", false);
        profileData.isProfile = true;
        profileData.nameLabel = nameLabel;
        menuButtons.add(profileData);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #374045;");

        Button btnTrello = createNavButton("📋", "Trello (Доски)", () -> loadTrello());
        Button btnHabits = createNavButton("✅", "Трекер привычек", () -> loadHabits());
        Button btnAI = createNavButton("🤖", "AI Чат", () -> loadAI());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnLogout = createNavButton("🚪", "Выход", () -> currentStage.setScene(LoginScene.createLoginScene(currentStage)));
        btnLogout.setStyle("-fx-text-fill: #f15c6d; -fx-background-color: transparent; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 12 15;");

        sidebar.getChildren().addAll(burgerBtn, profileBox, sep, btnTrello, btnHabits, btnAI, spacer, btnLogout);
    }

    private static Button createNavButton(String icon, String text, Runnable action) {
        Button btn = new Button();
        Label lbl = new Label(icon); lbl.setStyle("-fx-font-size: 18px;");
        btn.setGraphic(lbl);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setTooltip(new Tooltip(text));

        MenuButtonData data = new MenuButtonData(btn, text, icon, false);
        data.iconLabel = lbl;
        menuButtons.add(data);
        btn.setStyle(BTN_DEFAULT);

        btn.setOnAction(e -> {
            for(MenuButtonData d : menuButtons) {
                if(d.button!=null && !d.text.equals("Выход")) d.button.setStyle(BTN_DEFAULT);
            }
            if(!text.equals("Выход")) btn.setStyle(BTN_ACTIVE);
            action.run();
        });
        return btn;
    }

    private static void loadTrello() {
        try {
            mainContentLayout.setCenter(TrelloHomeScene.createTrelloHomeView(currentUser));
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Ошибка при загрузке Trello: " + e.getMessage());
        }
    }

    private static void loadHabits() {
        try {
            mainContentLayout.setCenter(HabitTrackerScene.createHabitsView(currentUser));
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Ошибка при загрузке Привычек: " + e.getMessage());
        }
    }

    private static void loadAI() {
        try {
            mainContentLayout.setCenter(ChatScene.createChatView(currentUser));
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Ошибка при загрузке AI: " + e.getMessage());
        }
    }

    // ==========================================
    // === ЛОГИКА ПРОФИЛЯ (DRAWER) - ПОЛНАЯ ===
    // ==========================================
    private static void showProfileOverlay() {
        StackPane overlayBackground = new StackPane();
        overlayBackground.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");
        overlayBackground.setOnMouseClicked(e -> {
            if (e.getTarget() == overlayBackground) rootStack.getChildren().remove(overlayBackground);
        });

        VBox profilePanel = new VBox();
        profilePanel.setPrefWidth(350);
        profilePanel.setMaxWidth(350);
        profilePanel.setMaxHeight(Double.MAX_VALUE);
        profilePanel.setStyle("-fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 0);");
        StackPane.setAlignment(profilePanel, Pos.TOP_LEFT);

        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #00a884;");

        Button closeBtn = new Button("←");
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 20px; -fx-cursor: hand; -fx-font-weight: bold;");
        closeBtn.setOnAction(e -> rootStack.getChildren().remove(overlayBackground));

        Label title = new Label("Профиль");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        header.getChildren().addAll(closeBtn, title);

        VBox content = new VBox(20);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(30, 20, 20, 20));

        StackPane avatarPane = new StackPane();
        Label bigAvatar = new Label(getUserInitial());
        bigAvatar.setStyle("-fx-background-color: #cfd8dc; -fx-text-fill: white; -fx-font-size: 60px; -fx-font-weight: bold; -fx-alignment: center; -fx-background-radius: 100; -fx-min-width: 150; -fx-min-height: 150;");

        if (currentUser.getAvatarPath() != null) {
            try {
                Image img = new Image(currentUser.getAvatarPath());
                ImageView imgView = new ImageView(img);
                imgView.setFitWidth(150); imgView.setFitHeight(150);
                Circle clip = new Circle(75, 75, 75);
                imgView.setClip(clip);
                bigAvatar.setGraphic(imgView);
                bigAvatar.setText("");
            } catch (Exception e) {}
        }

        Button editPhotoBtn = new Button("📷");
        editPhotoBtn.setStyle("-fx-background-color: #00a884; -fx-text-fill: white; -fx-background-radius: 50; -fx-cursor: hand; -fx-padding: 8;");
        editPhotoBtn.setOnAction(e -> {
            handlePhotoEdit();
            rootStack.getChildren().remove(overlayBackground);
            showProfileOverlay();
        });
        StackPane.setAlignment(editPhotoBtn, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(editPhotoBtn, new Insets(0, 10, 10, 0));
        avatarPane.getChildren().addAll(bigAvatar, editPhotoBtn);
        avatarPane.setMaxSize(150, 150);

        HBox nameBox = createEditableRow("👤", currentUser.getDisplayName(), "Имя", () -> {
            handleNameEdit();
            rootStack.getChildren().remove(overlayBackground);
            showProfileOverlay();
        });
        String bday = (currentUser.getBirthday() != null) ? currentUser.getBirthday() : "Не указано";
        HBox bdayBox = createEditableRow("🎂", bday, "День рождения", () -> {
            handleBirthdayEdit();
            rootStack.getChildren().remove(overlayBackground);
            showProfileOverlay();
        });
        String phone = (currentUser.getPhone() != null) ? currentUser.getPhone() : "Не указан";
        HBox phoneBox = createStaticRow("📞", phone, "Телефон");
        HBox emailBox = createStaticRow("📧", currentUser.getEmail(), "E-mail");

        content.getChildren().addAll(avatarPane, new Separator(), nameBox, new Separator(), bdayBox, new Separator(), phoneBox, emailBox);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-border-color: transparent; -fx-background-color: transparent;");

        profilePanel.getChildren().addAll(header, scrollPane);
        overlayBackground.getChildren().add(profilePanel);

        TranslateTransition tt = new TranslateTransition(Duration.millis(250), profilePanel);
        tt.setFromX(-350); tt.setToX(0); tt.play();

        FadeTransition ft = new FadeTransition(Duration.millis(250), overlayBackground);
        ft.setFromValue(0); ft.setToValue(1);
        ft.play();

        rootStack.getChildren().add(overlayBackground);
    }

    private static void handleNameEdit() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Изменить имя");
        dialog.setHeaderText("Введите имя и фамилию");
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField firstNameField = new TextField(currentUser.getFirstName());
        TextField lastNameField = new TextField(currentUser.getLastName());
        VBox box = new VBox(10, new Label("Имя:"), firstNameField, new Label("Фамилия:"), lastNameField);
        box.setPadding(new Insets(20));
        dialogPane.setContent(box);
        if (dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            currentUser.setFirstName(firstNameField.getText());
            currentUser.setLastName(lastNameField.getText());
            UserDAO.updateUserProfile(currentUser);
        }
    }

    private static void handleBirthdayEdit() {
        TextInputDialog dialog = new TextInputDialog(currentUser.getBirthday());
        dialog.setTitle("День рождения");
        dialog.setHeaderText("Введите дату");
        dialog.setContentText("Формат (ДД.ММ.ГГГГ):");
        dialog.showAndWait().ifPresent(date -> {
            currentUser.setBirthday(date);
            UserDAO.updateUserProfile(currentUser);
        });
    }

    private static void handlePhotoEdit() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        File selectedFile = fileChooser.showOpenDialog(currentStage);
        if (selectedFile != null) {
            currentUser.setAvatarPath(selectedFile.toURI().toString());
            UserDAO.updateUserProfile(currentUser);
        }
    }

    private static HBox createEditableRow(String icon, String value, String subtitle, Runnable onEdit) {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 0, 10, 5));
        Label iconLbl = new Label(icon); iconLbl.setStyle("-fx-font-size: 22px; -fx-text-fill: #8696a0;");
        VBox textBox = new VBox(2);
        Label valueLbl = new Label(value); valueLbl.setStyle("-fx-font-size: 15px; -fx-text-fill: #111b21; -fx-font-weight: bold;");
        Label subLbl = new Label(subtitle); subLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #667781;");
        textBox.getChildren().addAll(valueLbl, subLbl);
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Button editBtn = new Button("✎"); editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #00a884; -fx-font-size: 18px; -fx-cursor: hand;");
        editBtn.setOnAction(e -> onEdit.run());
        row.getChildren().addAll(iconLbl, textBox, spacer, editBtn);
        return row;
    }

    private static HBox createStaticRow(String icon, String value, String subtitle) {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 0, 10, 5));
        Label iconLbl = new Label(icon); iconLbl.setStyle("-fx-font-size: 22px; -fx-text-fill: #8696a0;");
        VBox textBox = new VBox(2);
        Label valueLbl = new Label(value); valueLbl.setStyle("-fx-font-size: 15px; -fx-text-fill: #111b21;");
        Label subLbl = new Label(subtitle); subLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #667781;");
        textBox.getChildren().addAll(valueLbl, subLbl);
        row.getChildren().addAll(iconLbl, textBox);
        return row;
    }

    private static String getUserInitial() {
        if (currentUser.getFirstName() != null && !currentUser.getFirstName().isEmpty())
            return currentUser.getFirstName().substring(0, 1).toUpperCase();
        return currentUser.getUsername().length() > 0 ? currentUser.getUsername().substring(0, 1).toUpperCase() : "U";
    }

    private static class MenuButtonData {
        Button button; String text; Label iconLabel; boolean isProfile = false; Label nameLabel;
        public MenuButtonData(Button b, String t, String i, boolean a) { button=b; text=t; }
    }
}