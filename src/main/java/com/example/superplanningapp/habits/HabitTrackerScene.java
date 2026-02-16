package com.example.superplanningapp.habits;

import com.example.superplanningapp.MenuScene;
import com.example.superplanningapp.User;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class HabitTrackerScene {

    private static User currentUser;
    private static YearMonth currentYearMonth;
    private static LocalDate selectedDate;

    private static Label monthYearLabel;
    private static GridPane calendarGrid;
    private static VBox habitsListContainer;
    private static Label progressPercentLabel;
    private static Label progressCountLabel;

    // Флаг, чтобы не спамить кликами, пока идет загрузка
    private static boolean isLoading = false;

    public static BorderPane createHabitsView(User user) {
        currentUser = user;
        currentYearMonth = YearMonth.now();
        selectedDate = LocalDate.now();

        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f4f5f7;");

        VBox topSection = createTopSection();
        mainLayout.setTop(topSection);

        // --- ЦЕНТР ---
        calendarGrid = new GridPane();
        calendarGrid.setAlignment(Pos.CENTER);
        calendarGrid.setHgap(10);
        calendarGrid.setVgap(10);
        calendarGrid.setPadding(new Insets(20));
        calendarGrid.getStyleClass().add("card-view");

        habitsListContainer = new VBox(15);
        habitsListContainer.setPadding(new Insets(20));

        ScrollPane scrollPane = new ScrollPane();
        VBox contentBox = new VBox(20, calendarGrid, habitsListContainer);
        contentBox.setPadding(new Insets(20));
        contentBox.setAlignment(Pos.TOP_CENTER);

        scrollPane.setContent(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        mainLayout.setCenter(scrollPane);

        // Запускаем первичное обновление
        refreshAllData();

        return mainLayout;
    }

    // Метод для полного обновления экрана (вызывает всё асинхронно)
    private static void refreshAllData() {
        if (isLoading) return; // Защита от двойного клика
        isLoading = true;

        // Запускаем задачу в фоновом потоке
        CompletableFuture.runAsync(() -> {
            // 1. Получаем данные для КАЛЕНДАРЯ
            int totalHabits = HabitDAO.getTotalHabitsCount(currentUser.getId());
            Map<Integer, Integer> monthlyStats = HabitDAO.getMonthlyCompletionCounts(
                    currentUser.getId(),
                    currentYearMonth.getYear(),
                    currentYearMonth.getMonthValue()
            );

            // 2. Получаем данные для СПИСКА ПРИВЫЧЕК
            List<Habit> habits = HabitDAO.getHabitsForUser(currentUser.getId(), selectedDate);

            // 3. Возвращаемся в UI поток для рисования
            Platform.runLater(() -> {
                updateCalendarUI(totalHabits, monthlyStats);
                updateHabitListUI(habits);
                updateStatisticsUI(habits); // Статистика берется из того же списка habits
                isLoading = false;
            });
        });
    }

    private static VBox createTopSection() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER);

        Button prevMonthBtn = new Button("<");
        prevMonthBtn.getStyleClass().add("button");
        prevMonthBtn.setOnAction(e -> {
            currentYearMonth = currentYearMonth.minusMonths(1);
            refreshAllData(); // Обновляем асинхронно
        });

        monthYearLabel = new Label();
        monthYearLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #172b4d;");
        updateMonthLabel(); // Устанавливаем текст сразу

        Button nextMonthBtn = new Button(">");
        nextMonthBtn.getStyleClass().add("button");
        nextMonthBtn.setOnAction(e -> {
            currentYearMonth = currentYearMonth.plusMonths(1);
            refreshAllData(); // Обновляем асинхронно
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addHabitBtn = new Button("+ Новая привычка");
        addHabitBtn.getStyleClass().addAll("button", "btn-success");
        addHabitBtn.setOnAction(e -> showAddHabitDialog());

        header.getChildren().addAll(prevMonthBtn, monthYearLabel, nextMonthBtn, spacer, addHabitBtn);

        HBox statsBox = new HBox(40);
        statsBox.setAlignment(Pos.CENTER);
        VBox stat1 = createStatCard("ПРОГРЕСС ЗА ДЕНЬ", true);
        VBox stat2 = createStatCard("ВЫПОЛНЕНО СЕГОДНЯ", false);
        statsBox.getChildren().addAll(stat1, stat2);

        root.getChildren().addAll(header, statsBox);
        return root;
    }

    private static VBox createStatCard(String title, boolean isPercent) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(15, 30, 15, 30));
        box.setStyle("-fx-background-color: #f4f5f7; -fx-background-radius: 8;");
        Label valueLabel = new Label("..."); // Пока грузится
        valueLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #0079bf;");
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b778c; -fx-font-weight: bold;");
        if (isPercent) progressPercentLabel = valueLabel;
        else progressCountLabel = valueLabel;
        box.getChildren().addAll(valueLabel, titleLabel);
        return box;
    }

    private static void updateMonthLabel() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("LLLL yyyy", new Locale("ru"));
        String monthText = currentYearMonth.format(formatter);
        monthYearLabel.setText(monthText.substring(0, 1).toUpperCase() + monthText.substring(1));
    }

    // === UI ОБНОВЛЕНИЯ (Вызываются внутри Platform.runLater) ===

    private static void updateCalendarUI(int totalHabits, Map<Integer, Integer> monthlyStats) {
        calendarGrid.getChildren().clear();
        updateMonthLabel();

        String[] daysOfWeek = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
        for (int i = 0; i < 7; i++) {
            Label dayName = new Label(daysOfWeek[i]);
            dayName.setStyle("-fx-text-fill: #6b778c; -fx-font-weight: bold;");
            GridPane.setHalignment(dayName, javafx.geometry.HPos.CENTER);
            calendarGrid.add(dayName, i, 0);
        }

        LocalDate firstOfMonth = currentYearMonth.atDay(1);
        int dayOfWeekOffset = firstOfMonth.getDayOfWeek().getValue() - 1;
        if (dayOfWeekOffset < 0) dayOfWeekOffset = 6;
        int daysInMonth = currentYearMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();

        int row = 1; int col = dayOfWeekOffset;
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentYearMonth.atDay(day);
            Button dayBtn = new Button(String.valueOf(day));
            dayBtn.getStyleClass().add("calendar-cell");
            dayBtn.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

            int completedCount = monthlyStats.getOrDefault(day, 0);
            String style = "";

            if (date.equals(selectedDate)) {
                dayBtn.getStyleClass().add("calendar-cell-selected");
            } else if (date.equals(today)) {
                dayBtn.getStyleClass().add("calendar-cell-today");
            } else if (totalHabits > 0 && !date.isAfter(today)) {
                if (completedCount == totalHabits) {
                    style = "-fx-background-color: #d1e7dd; -fx-text-fill: #0f5132; -fx-border-color: #badbcc;";
                } else if (completedCount == 0) {
                    style = "-fx-background-color: #f8d7da; -fx-text-fill: #842029; -fx-border-color: #f5c2c7;";
                }
            }
            if (!style.isEmpty()) dayBtn.setStyle(style);

            dayBtn.setOnAction(e -> {
                selectedDate = date;
                // При смене даты просто обновляем всё
                refreshAllData();
            });
            calendarGrid.add(dayBtn, col, row);
            col++;
            if (col > 6) { col = 0; row++; }
        }
    }

    private static void updateHabitListUI(List<Habit> habits) {
        habitsListContainer.getChildren().clear();
        DateTimeFormatter listFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("ru"));
        Label dateLabel = new Label("Привычки на " + selectedDate.format(listFormatter));
        dateLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #172b4d;");
        habitsListContainer.getChildren().add(dateLabel);

        if (habits.isEmpty()) {
            Label emptyLabel = new Label("У вас пока нет привычек. Добавьте первую!");
            emptyLabel.setStyle("-fx-text-fill: #6b778c; -fx-font-style: italic;");
            habitsListContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Habit habit : habits) {
            HBox habitRow = new HBox(15);
            habitRow.getStyleClass().add("habit-check-box");
            if (habit.isCompletedOnSelectedDate()) habitRow.getStyleClass().add("habit-check-box-completed");

            Button checkBox = new Button(habit.isCompletedOnSelectedDate() ? "✔" : "");
            checkBox.getStyleClass().add("habit-check-box-icon");
            if (habit.isCompletedOnSelectedDate()) checkBox.getStyleClass().add("habit-check-box-icon-checked");
            else checkBox.setStyle("-fx-background-color: white;");

            // --- ЛОГИКА КЛИКА ПО ЧЕКБОКСУ (АСИНХРОННО) ---
            checkBox.setOnAction(e -> handleToggle(habit));

            Label title = new Label(habit.getTitle());
            title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #172b4d;");

            Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
            Button deleteBtn = new Button("🗑");
            deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #eb5a46; -fx-cursor: hand;");
            deleteBtn.setOnAction(e -> handleDelete(habit));

            habitRow.getChildren().addAll(checkBox, title, spacer, deleteBtn);
            habitRow.setOnMouseClicked(e -> { if (e.getTarget() != deleteBtn) handleToggle(habit); });
            habitsListContainer.getChildren().add(habitRow);
        }
    }

    // Обработка клика по привычке в отдельном методе
    private static void handleToggle(Habit habit) {
        if (isLoading) return;

        // 1. Оптимистичное обновление (визуально меняем сразу, чтобы было быстро)
        // Но для надежности лучше просто запустить процесс:

        CompletableFuture.runAsync(() -> {
            boolean newState = !habit.isCompletedOnSelectedDate();
            HabitDAO.toggleHabitCompletion(habit.getId(), selectedDate, newState);
        }).thenRun(() -> {
            // После записи в БД обновляем интерфейс
            Platform.runLater(HabitTrackerScene::refreshAllData);
        });
    }

    private static void handleDelete(Habit habit) {
        if (isLoading) return;
        CompletableFuture.runAsync(() -> {
            HabitDAO.deleteHabit(habit.getId());
        }).thenRun(() -> {
            Platform.runLater(HabitTrackerScene::refreshAllData);
        });
    }

    private static void updateStatisticsUI(List<Habit> habits) {
        long completedCount = habits.stream().filter(Habit::isCompletedOnSelectedDate).count();
        int totalHabits = habits.size();

        progressCountLabel.setText(String.valueOf(completedCount));
        if (totalHabits > 0) {
            int percent = (int) ((completedCount * 100) / totalHabits);
            progressPercentLabel.setText(percent + "%");
        } else {
            progressPercentLabel.setText("0%");
        }
    }

    private static void showAddHabitDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Создать привычку");
        dialog.setHeaderText("Новая глобальная привычка");
        dialog.setContentText("Название:");
        dialog.initOwner(MenuScene.getStage());
        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                // Создаем в фоне
                CompletableFuture.runAsync(() -> {
                    HabitDAO.createHabit(currentUser.getId(), name.trim());
                }).thenRun(() -> {
                    Platform.runLater(HabitTrackerScene::refreshAllData);
                });
            }
        });
    }
}