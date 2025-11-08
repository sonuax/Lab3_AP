package main;

import battle.BattleOneOnOne;
import battle.TeamBattle;
import droids.Droid;
import javafx.animation.*;
import javafx.application.Application;
import javafx.application.Platform; // Імпорт для Platform.exit()
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import utils.FileManager;

import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class DroidBattleApp extends Application {

    private List<Droid> allDroids = new ArrayList<>();
    private List<Droid> team1 = new ArrayList<>();
    private List<Droid> team2 = new ArrayList<>();

    // --- UI Елементи ---
    private ListView<Droid> availableDroidsList = new ListView<>();
    private ListView<Droid> team1List = new ListView<>();
    private ListView<Droid> team2List = new ListView<>();
    private TextArea battleLog = new TextArea();
    private AnchorPane arenaPane = new AnchorPane(); // Панель для арени

    // --- Кеш зображень ---
    private Map<String, Image> droidImages = new HashMap<>();
    private Image arenaImage;

    // --- Для анімації бою ---
    private Map<String, ImageView> droidImageViews = new HashMap<>(); // Зберігаємо ImageView дроїдів
    private Map<String, Droid> currentBattleDroids = new HashMap<>(); // Для отримання даних про поточних дроїдів
    private Map<String, ProgressBar> droidHealthBars = new HashMap<>(); // Зберігаємо HP бари
    private Map<String, Text> droidHealthTexts = new HashMap<>(); // Зберігаємо ТЕКСТ HP
    private Map<String, Text> droidNameTexts = new HashMap<>(); // <<< НОВЕ: Зберігаємо ТЕКСТ ІМЕНІ
    private Timeline battleTimeline;
    private Iterator<String> logIterator;

    // Зберігаємо лог останнього бою
    private List<String> lastBattleLogLines = null;

    public static void main(String[] args) {
        launch(args);
    }

    // метод щоб відображає головне меню
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Droid Battle Arena");    // Встановлює заголовок головного вікна

        // Завантажуємо всю графіку
        loadImages();

        BorderPane root = new BorderPane(); // Створює головний контейнер, що ділить екран на 5 зон (Top, Left, Center, Right, Bottom)
        root.setPadding(new Insets(10));    // Додає невеликий відступ (10 пікселів) по краях вікна

        // Ліва панель (Доступні дроїди та створення)
        VBox leftPanel = new VBox(10);
        leftPanel.setPadding(new Insets(10));
        leftPanel.getChildren().addAll(
                new Label("Доступні дроїди"),
                availableDroidsList,
                createManagementButtons() // Кнопки "Створити", "Додати в команду"
        );
        root.setLeft(leftPanel);

        // Центральна панель (Арена та лог бою)
        VBox centerPanel = new VBox(10);
        setupArena(); // Встановлюємо фон арени
        battleLog.setEditable(false);
        battleLog.setPrefHeight(200);
        centerPanel.getChildren().addAll(arenaPane, battleLog);
        root.setCenter(centerPanel);

        // Права панель (Команди та старт)
        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(10));
        rightPanel.getChildren().addAll(
                new Label("Команда 1"),
                team1List,
                new Label("Команда 2"),
                team2List,
                createBattleButtons() // Кнопки "Бій 1v1", "Бій 3v3"
        );
        root.setRight(rightPanel);

        // Верхнє меню (Зберегти/Завантажити)
        root.setTop(createMenuBar());

        // Запускаємо
        Scene scene = new Scene(root, 1200, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // --- Налаштування графіки ---

    private void loadImages() {
        try {
            // ВАЖЛИВО: Переконайтеся, що ваші зображення у 'resources/images/'
            arenaImage = loadImage("/images/arena.png");
            droidImages.put("AssaultDroid", loadImage("/images/assault.png"));
            droidImages.put("DefenderDroid", loadImage("/images/defender.png"));
            droidImages.put("SniperDroid", loadImage("/images/sniper.png"));
            droidImages.put("HealerDroid", loadImage("/images/healer.png"));
            droidImages.put("BerserkerDroid", loadImage("/images/berserker.png"));
            droidImages.put("EnergyDrainerDroid", loadImage("/images/vampire.png"));
        } catch (Exception e) {
            battleLog.setText("ПОМИЛКА: Не вдалося завантажити зображення. Переконайтеся, що вони у 'resources/images'");
            e.printStackTrace();
        }
    }

    private Image loadImage(String path) {
        InputStream is = getClass().getResourceAsStream(path);
        if (is == null) {
            throw new IllegalArgumentException("Не знайдено файл: " + path);
        }
        return new Image(is);
    }

    private void setupArena() {
        arenaPane.setPrefSize(600, 400);
        if (arenaImage != null) {
            BackgroundImage bgImage = new BackgroundImage(
                    arenaImage,
                    BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, false, true)
            );
            arenaPane.setBackground(new Background(bgImage));
        } else {
            arenaPane.setStyle("-fx-background-color: #333;");
        }
    }



    // --- Створення кнопок та меню ---

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("Файл");

        MenuItem saveDroidsItem = new MenuItem("Зберегти дроїдів");
        saveDroidsItem.setOnAction(e -> saveDroids());

        MenuItem loadDroidsItem = new MenuItem("Завантажити дроїдів");
        loadDroidsItem.setOnAction(e -> loadDroids());

        MenuItem saveBattleItem = new MenuItem("Зберегти останній бій");
        saveBattleItem.setOnAction(e -> saveLastBattle()); // Новий метод

        MenuItem replayBattleItem = new MenuItem("Відтворити бій з файлу");
        replayBattleItem.setOnAction(e -> replayBattleFromFile()); // Новий метод

        MenuItem exitItem = new MenuItem("Вийти");
        exitItem.setOnAction(e -> Platform.exit()); // Використовуємо Platform.exit()

        fileMenu.getItems().addAll(
                saveDroidsItem,
                loadDroidsItem,
                new SeparatorMenuItem(),
                saveBattleItem,
                replayBattleItem,
                new SeparatorMenuItem(),
                exitItem
        );

        menuBar.getMenus().add(fileMenu);
        return menuBar;
    }

    // метод створення кнопок для керування
    private VBox createManagementButtons() {
        Button createBtn = new Button("Створити Дроїда");
        createBtn.setOnAction(e -> showCreateDroidDialog());

        Button addTeam1Btn = new Button("-> в Команду 1");
        addTeam1Btn.setOnAction(e -> addSelectedToTeam(availableDroidsList, team1, team1List));

        Button addTeam2Btn = new Button("-> в Команду 2");
        addTeam2Btn.setOnAction(e -> addSelectedToTeam(availableDroidsList, team2, team2List));

        Button clearTeamsBtn = new Button("Очистити команди");
        clearTeamsBtn.setOnAction(e -> clearTeams());

        VBox buttonBox = new VBox(10, createBtn, addTeam1Btn, addTeam2Btn, clearTeamsBtn);
        buttonBox.setAlignment(Pos.CENTER);
        return buttonBox;
    }

    // метод для створення кнопок для бою
    private VBox createBattleButtons() {
        // Ручний вибір
        Button battle1v1Btn = new Button("Бій 1 на 1 (Ручний)");
        battle1v1Btn.setOnAction(e -> startOneOnOneBattle());

        Button battleTeamBtn = new Button("Бій Команд (Ручний)");
        battleTeamBtn.setOnAction(e -> startTeamBattle());

        Button autoBattle1v1Btn = new Button("Авто-бій 1v1");
        autoBattle1v1Btn.setOnAction(e -> startAutoOneOnOneBattle());

        Button autoBattleTeamBtn = new Button("Авто-бій Команд");
        autoBattleTeamBtn.setOnAction(e -> startAutoTeamBattle());

        VBox buttonBox = new VBox(10, battle1v1Btn, battleTeamBtn, new Separator(), autoBattle1v1Btn, autoBattleTeamBtn);
        buttonBox.setAlignment(Pos.CENTER);
        return buttonBox;
    }

    // метод викликає діалогове вікно для створення нового дроїда
    private void showCreateDroidDialog() {
        // Створюємо екземпляр кастомного діалогового вікна (CreateDroidDialog)
        // передаємо в нього список 'allDroids',
        // щоб вікно могло перевірити, які скіни вже зайняті.
        CreateDroidDialog dialog = new CreateDroidDialog(allDroids);

        // Показуємо вікно користувачеві і чекаємо, доки він не натисне "Створити"
        // 'Optional' - це контейнер, який може містити (або не містити) результат
        Optional<Droid> result = dialog.showAndWait();
        result.ifPresent(droid -> {
            allDroids.add(droid); // Додаємо нового дроїда
            availableDroidsList.getItems().add(droid); // Оновлюємо список
            System.out.println("Створено: " + droid);
          //  FileManager.saveDroids(allDroids); // Зберігаємо автоматично
        });
    }

// метод викликається, коли користувач натискає кнопку "-> в Команду 1" або "-> в Команду 2"
    private void addSelectedToTeam(ListView<Droid> sourceList, List<Droid> targetTeam, ListView<Droid> targetUiList) {
        Droid selected = sourceList.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return; // Нічого не вибрано, нічого не робимо
        }

        // === Перевіряємо розмір команди ===
        if (targetTeam.size() >= 3) {
            // Якщо в команді вже є 3 дроїди, показуємо сповіщення
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Команда заповнена");
            alert.setHeaderText("Досягнуто ліміту дроїдів у команді");
            alert.setContentText("У кожній команді може бути не більше 3 дроїдів.");
            alert.showAndWait();
        } else {
            // Якщо місце є, додаємо дроїда
            targetTeam.add(selected);
            targetUiList.getItems().add(selected);
            allDroids.remove(selected);
            updateAvailableList();
        }
    }

    /**
     * Знаходить дроїда у головному списку 'allDroids' за його іменем.
     * @param name Ім'я дроїда
     * @return Optional, що містить дроїда, або порожній, якщо не знайдено
     */
    private Optional<Droid> findDroidByName(String name) {
        return allDroids.stream()
                .filter(d -> d.getName().equals(name))
                .findFirst();
    }

// метод викликається, коли користувач натискає "Очистити команди"
    private void clearTeams() {
        if (battleTimeline != null) {
            battleTimeline.stop(); // Зупиняємо бій, якщо він іде
        }
        // Повертаємо дроїдів з команд у загальний список
        allDroids.addAll(team1);
        allDroids.addAll(team2);
        team1.clear();
        team2.clear();

        updateAvailableList();
        team1List.getItems().clear();
        team2List.getItems().clear();

        arenaPane.getChildren().clear(); // Очищуємо арену
        droidImageViews.clear();
        currentBattleDroids.clear();
        droidHealthBars.clear();
        droidHealthTexts.clear();
        droidNameTexts.clear(); // <<< ОЧИЩЕННЯ ІМЕН
    }

    private void updateAvailableList() {
        availableDroidsList.getItems().clear();
        availableDroidsList.getItems().addAll(allDroids);
    }

    private void saveDroids() {
        if (FileManager.saveDroids(allDroids)) {
            battleLog.setText("Дроїдів успішно збережено.");
        } else {
            battleLog.setText("Помилка збереження дроїдів.");
        }
    }

    private void loadDroids() {
        allDroids = FileManager.loadDroids();
        updateAvailableList();
        battleLog.setText("Дроїдів завантажено.");
    }

    // --- Логіка Битви (Без змін) ---

    private void startOneOnOneBattle() {
        if (team1.size() < 1 || team2.size() < 1) {
            battleLog.setText("Потрібно обрати хоча б одного дроїда в кожну команду.");
            return;
        }

        // Беремо ОРИГІНАЛІВ (не клонів) з команд
        Droid originalD1 = team1.get(0);
        Droid originalD2 = team2.get(0);

        // Клонуємо їх для бою та відображення
        Droid d1Clone = originalD1.cloneDroid();
        Droid d2Clone = originalD2.cloneDroid();

        displayDroidsOnArena(List.of(d1Clone), List.of(d2Clone));

        // Запускаємо логіку бою
        List<String> logLines = BattleOneOnOne.start(d1Clone, d2Clone);

        // === створюємо лог з метаданими ===
        List<String> fullLogWithMeta = new ArrayList<>();
        // Додаємо "секретні" рядки, які описують, хто в командах
        fullLogWithMeta.add("#TEAM1:" + originalD1.getName());
        fullLogWithMeta.add("#TEAM2:" + originalD2.getName());
        // Додаємо сам лог бою
        fullLogWithMeta.addAll(logLines);

        // Зберігаємо повний лог (з #TEAM) для кнопки "Зберегти"
        this.lastBattleLogLines = fullLogWithMeta;

        // Анімацію запускаємо лише з чистим логом (без #TEAM)
        playBattleLog(logLines);
    }

    private void startTeamBattle() {
        if (team1.isEmpty() || team2.isEmpty()) {
            battleLog.setText("Команди не можуть бути порожніми.");
            return;
        }

        // Клонуємо команди для бою
        List<Droid> team1Clone = cloneTeam(team1);
        List<Droid> team2Clone = cloneTeam(team2);

        displayDroidsOnArena(team1Clone, team2Clone);

        // Запускаємо логіку бою
        List<String> logLines = TeamBattle.start(team1Clone, team2Clone);

        // ===  Створюємо лог з метаданими ===
        List<String> fullLogWithMeta = new ArrayList<>();

        // Збираємо імена всіх дроїдів з КОМАНДИ 1 (оригіналів)
        String team1Names = team1.stream().map(Droid::getName).collect(Collectors.joining(","));
        // Збираємо імена з КОМАНДИ 2
        String team2Names = team2.stream().map(Droid::getName).collect(Collectors.joining(","));

        // Додаємо "секретні" рядки
        fullLogWithMeta.add("#TEAM1:" + team1Names);
        fullLogWithMeta.add("#TEAM2:" + team2Names);
        fullLogWithMeta.addAll(logLines);

        // Зберігаємо повний лог (з #TEAM)
        this.lastBattleLogLines = fullLogWithMeta;

        // Анімацію запускаємо з чистим логом (без #TEAM)
        playBattleLog(logLines);
    }

    // авто-бій 1на1
    private void startAutoOneOnOneBattle() {
        if (allDroids.size() < 2) {
            battleLog.setText("Потрібно щонайменше 2 дроїди у списку 'Доступні' для авто-бою.");
            return;
        }
        clearTeams(); // Очищуємо арену та списки команд

        Random rand = new Random();
        // Створюємо копію, щоб безпечно обирати
        List<Droid> available = new ArrayList<>(allDroids);

        Droid d1 = available.remove(rand.nextInt(available.size()));
        Droid d2 = available.remove(rand.nextInt(available.size()));

        // Додаємо в логіку команд
        team1.add(d1);
        team2.add(d2);

        // Забираємо з 'Доступних'
        allDroids.remove(d1);
        allDroids.remove(d2);

        // Оновлюємо UI
        updateAvailableList();
        team1List.getItems().add(d1);
        team2List.getItems().add(d2);

        battleLog.setText("Авто-вибір 1v1: " + d1.getName() + " vs " + d2.getName() + "\n");

        // Запускаємо бій з уже обраними дроїдами
        startOneOnOneBattle();
    }

    private void startAutoTeamBattle() {
        if (allDroids.size() < 2) {
            battleLog.setText("Потрібно щонайменше 2 дроїди у списку 'Доступні' для авто-бою.");
            return;
        }
        clearTeams(); // Очищуємо арену та списки команд

        Random rand = new Random();
        List<Droid> available = new ArrayList<>(allDroids); // Копія для вибору

        // Формуємо команду 1 (максимум 3)
        for (int i = 0; i < 3 && !available.isEmpty(); i++) {
            team1.add(available.remove(rand.nextInt(available.size())));
        }

        // Формуємо команду 2 (максимум 3)
        for (int i = 0; i < 3 && !available.isEmpty(); i++) {
            team2.add(available.remove(rand.nextInt(available.size())));
        }

        // Перевірка, чи вдалося сформувати
        if (team1.isEmpty() || team2.isEmpty()) {
            battleLog.setText("Недостатньо дроїдів для формування двох команд.");
            // Повертаємо дроїдів назад, якщо бій не відбувся
            clearTeams(); // clearTeams поверне їх назад у allDroids
            return;
        }

        // Оновлюємо головний список
        allDroids.removeAll(team1);
        allDroids.removeAll(team2);

        // Оновлюємо UI
        updateAvailableList();
        team1List.getItems().addAll(team1);
        team2List.getItems().addAll(team2);

        battleLog.setText("Команди сформовано автоматично.\n");
        battleLog.appendText("Команда 1: " + team1.stream().map(Droid::getName).collect(Collectors.toList()) + "\n");
        battleLog.appendText("Команда 2: " + team2.stream().map(Droid::getName).collect(Collectors.toList()) + "\n");

        // Запускаємо бій
        startTeamBattle();
    }

    private List<Droid> cloneTeam(List<Droid> team) {
        List<Droid> newTeam = new ArrayList<>();
        for (Droid d : team) newTeam.add(d.cloneDroid());
        return newTeam;
    }

    // записати у файл останній бій
    private void saveLastBattle() {
        if (lastBattleLogLines == null || lastBattleLogLines.isEmpty()) {
            battleLog.setText("Немає бою для збереження. Спочатку проведіть бій.");
            return;
        }

        // Перетворюємо список рядків на один великий рядок
        String fullLog = String.join("\n", lastBattleLogLines);

        // Використовуємо FileManager
        FileManager.save(fullLog);
        battleLog.setText("Останній бій успішно збережено у " + FileManager.BATTLE_LOG_FILE);
    }

// відтворення бою з файлу
    /**
     * Новий метод: Завантажує бій з файлу та відтворює його
     * з ПОВНОЮ АНІМАЦІЄЮ.
     */
    private void replayBattleFromFile() {
        // 1. Зчитуємо файл, який містить рядки #TEAM та сам лог
        List<String> logLinesFromFile = FileManager.readBattleLog();

        if (logLinesFromFile.isEmpty()) {
            battleLog.setText("Не вдалося завантажити лог бою. Файл не знайдено або він порожній.");
            return;
        }

        // Очищуємо арену та списки
        clearTeams();
        battleLog.setText("Відтворення бою з файлу...\n");

        // === НОВА ЛОГІКА ВІДТВОРЕННЯ ===

        // 2. Готуємо списки
        List<Droid> replayTeam1 = new ArrayList<>(); // Дроїди для лівої сторони
        List<Droid> replayTeam2 = new ArrayList<>(); // Дроїди для правої сторони
        List<String> cleanLogForAnimation = new ArrayList<>(); // Лог БЕЗ рядків #TEAM

        // 3. Розбираємо (парсимо) завантажений лог
        for (String line : logLinesFromFile) {
            if (line.startsWith("#TEAM1:")) {
                // Ми знайшли рядок з командою 1!
                String[] names = line.substring(7).split(","); // Отримуємо імена
                for (String name : names) {
                    // Знаходимо дроїда з цим іменем у нашому головному списку 'allDroids'
                    findDroidByName(name).ifPresent(replayTeam1::add);
                }
            } else if (line.startsWith("#TEAM2:")) {
                // Ми знайшли рядок з командою 2!
                String[] names = line.substring(7).split(",");
                for (String name : names) {
                    findDroidByName(name).ifPresent(replayTeam2::add);
                }
            } else {
                // Це звичайний рядок логу (напр. "атакує...")
                cleanLogForAnimation.add(line);
            }
        }

        // 4. Перевіряємо, чи вдалося нам знайти команди
        if (replayTeam1.isEmpty() || replayTeam2.isEmpty()) {
            battleLog.appendText("ПОМИЛКА: Не вдалося розпізнати команди з файлу логу (можливо, це старий файл).\n");
            // Якщо не вдалося, просто показуємо текст, як і раніше
            playBattleLog(logLinesFromFile);
            return;
        }

        // 5. УСПІХ! Ми знаємо, хто бився.
        // Клонуємо дроїдів (щоб відтворення не "вбило" оригінали)
        List<Droid> team1Clone = cloneTeam(replayTeam1);
        List<Droid> team2Clone = cloneTeam(replayTeam2);

        // Малюємо їх на арені
        displayDroidsOnArena(team1Clone, team2Clone);

        // 6. Запускаємо анімацію, використовуючи "чистий" лог
        playBattleLog(cleanLogForAnimation);
    }

    // --- Методи Анімації ---

    private void playBattleLog(List<String> logLines) {
        battleLog.clear();
        logIterator = logLines.iterator();

        if (battleTimeline != null) {
            battleTimeline.stop();
        }

        // <<< 2500 мс (2.5 секунди) для затримки між ходами >>>
        battleTimeline = new Timeline(new KeyFrame(Duration.millis(1000), e -> {
            if (logIterator.hasNext()) {
                String line = logIterator.next();
                battleLog.appendText(line + "\n");
                battleLog.setScrollTop(Double.MAX_VALUE);
                animateBattleLine(line); // Запускаємо анімацію для цього рядка
            } else {
                battleTimeline.stop(); // Бій завершено
            }
        }));
        battleTimeline.setCycleCount(Timeline.INDEFINITE);
        battleTimeline.play();
    }

    /**
     * "Дешифратор" логу. Читає рядок і вирішує, яку анімацію запустити.
     */
    private void animateBattleLine(String line) {

        // Шаблони regex
        Pattern attackPattern = Pattern.compile(".*?(\\S+) атакує (\\S+) та завдає (\\d+) шкоди");
        Pattern healPattern = Pattern.compile(".*?(\\S+) лікує (\\S+) на (\\d+) HP");
        Pattern energyDrainPattern = Pattern.compile(".*?(\\S+) краде (\\d+) енергії у (\\S+)");
        Pattern destroyedPattern = Pattern.compile(".*?(\\S+) знищено!");
        Pattern hpUpdatePattern = Pattern.compile(".*?(\\S+) HP: (\\d+)");

        // Matchers
        Matcher attackMatcher = attackPattern.matcher(line);
        Matcher healMatcher = healPattern.matcher(line);
        Matcher energyDrainMatcher = energyDrainPattern.matcher(line);
        Matcher destroyedMatcher = destroyedPattern.matcher(line);
        Matcher hpUpdateMatcher = hpUpdatePattern.matcher(line);

        // --- Логіка ---
        // Спочатку оновлюємо HP
        if (hpUpdateMatcher.find()) {
            String droidName = hpUpdateMatcher.group(1);
            int currentHp = Integer.parseInt(hpUpdateMatcher.group(2));
            updateDroidHealthBar(droidName, currentHp);
            updateDroidHealthText(droidName, currentHp);
        }

        // Тепер перевіряємо інші події
        if (attackMatcher.find()) {
            String attackerName = attackMatcher.group(1);
            String targetName = attackMatcher.group(2);
            int damage = Integer.parseInt(attackMatcher.group(3));
            performAttackAnimation(attackerName, targetName, damage);
        }

        if (healMatcher.find()) {
            String healerName = healMatcher.group(1);
            String targetName = healMatcher.group(2);
            int healAmount = Integer.parseInt(healMatcher.group(3));
            performHealAnimation(healerName, targetName, healAmount);
        }

        if (energyDrainMatcher.find()) {
            String drainerName = energyDrainMatcher.group(1);
            int energyAmount = Integer.parseInt(energyDrainMatcher.group(2));
            String targetName = energyDrainMatcher.group(3);
            performEnergyDrainAnimation(drainerName, targetName, energyAmount);
        }

        if (destroyedMatcher.find()) {
            String destroyedDroidName = destroyedMatcher.group(1);

            updateDroidHealthBar(destroyedDroidName, 0);
            updateDroidHealthText(destroyedDroidName, 0);

            removeDroidFromArena(destroyedDroidName);
        }
    }

    /**
     * Анімація "пострілу"
     */
    private void performAttackAnimation(String attackerName, String targetName, int damage) {
        ImageView attackerView = droidImageViews.get(attackerName);
        ImageView targetView = droidImageViews.get(targetName);

        if (attackerView != null && targetView != null) {
            Circle projectile = new Circle(5, Color.ORANGERED);
            projectile.setStroke(Color.WHITE);
            projectile.setStrokeWidth(1);

            double startX = attackerView.getBoundsInParent().getMinX() + attackerView.getBoundsInParent().getWidth() / 2;
            double startY = attackerView.getBoundsInParent().getMinY() + attackerView.getBoundsInParent().getHeight() / 2;

            double endX = targetView.getBoundsInParent().getMinX() + targetView.getBoundsInParent().getWidth() / 2;
            double endY = targetView.getBoundsInParent().getMinY() + targetView.getBoundsInParent().getHeight() / 2;

            projectile.setTranslateX(startX);
            projectile.setTranslateY(startY);
            arenaPane.getChildren().add(projectile);

            TranslateTransition shoot = new TranslateTransition(Duration.millis(300), projectile);
            shoot.setToX(endX);
            shoot.setToY(endY);
            shoot.setOnFinished(e -> {
                arenaPane.getChildren().remove(projectile);
                animateDamageTaken(targetName, damage);
            });
            shoot.play();
        }
    }

    /**
     * Анімація лікування
     */
    private void performHealAnimation(String healerName, String targetName, int healAmount) {
        ImageView targetView = droidImageViews.get(targetName);
        if (targetView != null) {
            Text healText = new Text("+" + healAmount + " HP");
            healText.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            healText.setFill(Color.LIGHTGREEN);
            healText.setStroke(Color.BLACK);
            healText.setStrokeWidth(0.5);

            displayFloatingText(targetView, healText);
        }
    }

    /**
     * Анімація викрадення енергії
     */
    private void performEnergyDrainAnimation(String drainerName, String targetName, int energyAmount) {
        ImageView targetView = droidImageViews.get(targetName);
        if (targetView != null) {
            Text energyText = new Text("-" + energyAmount + " EN");
            energyText.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            energyText.setFill(Color.DEEPSKYBLUE);

            displayFloatingText(targetView, energyText);
        }
    }

    /**
     * Анімація отримання шкоди
     */
    private void animateDamageTaken(String targetName, int damage) {
        ImageView targetView = droidImageViews.get(targetName);
        if (targetView != null) {
            TranslateTransition shake = new TranslateTransition(Duration.millis(50), targetView);
            shake.setFromX(-5);
            shake.setToX(5);
            shake.setCycleCount(4);
            shake.setAutoReverse(true);
            shake.setOnFinished(e -> targetView.setTranslateX(0));
            shake.play();

            ColorAdjust redEffect = new ColorAdjust();
            redEffect.setBrightness(0.5);
            redEffect.setContrast(0.5);
            redEffect.setHue(0.0); // Червоний
            targetView.setEffect(redEffect);

            new Timeline(
                    new KeyFrame(Duration.millis(200), e -> targetView.setEffect(null))
            ).play();

            Text damageText = new Text("-" + damage);
            damageText.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            damageText.setFill(Color.RED);

            displayFloatingText(targetView, damageText);
        }
    }

    /**
     * Показує плаваючий текст
     */
    private void displayFloatingText(ImageView targetView, Text textNode) {
        double x = targetView.getBoundsInParent().getMinX() + (targetView.getBoundsInParent().getWidth() / 2) - (textNode.getLayoutBounds().getWidth() / 2);
        double y = targetView.getBoundsInParent().getMinY() - 20;

        textNode.setX(x);
        textNode.setY(y);

        arenaPane.getChildren().add(textNode);

        FadeTransition fade = new FadeTransition(Duration.millis(1200), textNode);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);

        TranslateTransition moveUp = new TranslateTransition(Duration.millis(1200), textNode);
        moveUp.setByY(-40);

        ParallelTransition parallel = new ParallelTransition(fade, moveUp);
        parallel.setOnFinished(e -> arenaPane.getChildren().remove(textNode));
        parallel.play();
    }

    /**
     * Анімація зникнення (смерті) дроїда
     * видалення тексту імені
     */
    private void removeDroidFromArena(String droidName) {
        ImageView droidView = droidImageViews.remove(droidName);
        currentBattleDroids.remove(droidName);
        ProgressBar hpBar = droidHealthBars.remove(droidName);
        Text hpText = droidHealthTexts.remove(droidName);
        Text nameText = droidNameTexts.remove(droidName); // <<< ВИДАЛЯЄМО ІМ'Я

        if (droidView != null) {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(500), droidView);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(e -> arenaPane.getChildren().remove(droidView));
            fadeOut.play();
        }
        if (hpBar != null) {
            FadeTransition fadeOutBar = new FadeTransition(Duration.millis(500), hpBar);
            fadeOutBar.setToValue(0);
            fadeOutBar.setOnFinished(e -> arenaPane.getChildren().remove(hpBar));
            fadeOutBar.play();
        }
        if (hpText != null) {
            FadeTransition fadeOutText = new FadeTransition(Duration.millis(500), hpText);
            fadeOutText.setToValue(0);
            fadeOutText.setOnFinished(e -> arenaPane.getChildren().remove(hpText));
            fadeOutText.play();
        }

        // Зникнення тексту імені
        if (nameText != null) {
            FadeTransition fadeOutName = new FadeTransition(Duration.millis(500), nameText);
            fadeOutName.setToValue(0);
            fadeOutName.setOnFinished(e -> arenaPane.getChildren().remove(nameText));
            fadeOutName.play();
        }
    }

    // === ДОПОМІЖНІ МЕТОДИ ДЛЯ HP БАРІВ ТА ТЕКСТУ ===

    /**
     * Оновлює вигляд HP бару (колір та заповнення)
     */
    private void updateDroidHealthBar(String droidName, int currentHp) {
        ProgressBar hpBar = droidHealthBars.get(droidName);
        Droid droid = currentBattleDroids.get(droidName);
        if (hpBar != null && droid != null) {
            double maxHp = droid.getMaxHp();

            // Затискаємо значення HP між 0 та maxHp
            int effectiveHp = Math.max(0, currentHp);
            double progress = (effectiveHp / maxHp);

            Timeline timeline = new Timeline(
                    new KeyFrame(Duration.millis(300),
                            new KeyValue(hpBar.progressProperty(), progress)
                    )
            );
            timeline.play();

            updateHealthBarColor(hpBar, effectiveHp, (int)maxHp);
        }
    }

    /**
     * Встановлює колір HP бару (червоний або зелений)
     */
    private void updateHealthBarColor(ProgressBar hpBar, int currentHp, int maxHp) {
        double percentage = (double)currentHp / maxHp;
        if (percentage <= 0.25) { // 25% - поріг для червоного (включно з 0)
            hpBar.setStyle("-fx-accent: red; -fx-control-inner-background: rgba(40, 40, 40, 0.8);");
        } else {
            hpBar.setStyle("-fx-accent: lightgreen; -fx-control-inner-background: rgba(40, 40, 40, 0.8);");
        }
    }

    /**
     * Оновлює текстовий напис HP
     */
    private void updateDroidHealthText(String droidName, int currentHp) {
        Text hpText = droidHealthTexts.get(droidName);
        Droid droid = currentBattleDroids.get(droidName);
        if (hpText != null && droid != null) {

            // Затискаємо значення HP
            int effectiveHp = Math.max(0, currentHp);

            hpText.setText(effectiveHp + " / " + droid.getMaxHp());
            // Додатково: робимо текст червоним, якщо HP мало
            if ((double)effectiveHp / droid.getMaxHp() <= 0.25) {
                hpText.setFill(Color.RED);
            } else {
                hpText.setFill(Color.WHITE);
            }
        }
    }


    /**
     * Завантажує зображення дроїда за його skinId (іменем файлу).
     * Якщо скін не знайдено (напр. "DefenderDroid_1.png"),
     * він спробує завантажити базовий (напр. "DefenderDroid").
     */
    private Image loadDroidImage(String skinFileName) {
        // 1. Перевіряємо, чи є вже такий скін у кеші
        if (droidImages.containsKey(skinFileName)) {
            return droidImages.get(skinFileName);
        }

        // 2. Якщо немає, завантажуємо його
        try {
            String path = "/images/" + skinFileName;
            InputStream is = getClass().getResourceAsStream(path);

            if (is == null) {
                // Якщо файл скіна (напр. DefenderDroid_1.png) не знайдено
                System.out.println("ПОМИЛКА: Не знайдено скін: " + path + ". Використовується стандартний.");

                // Беремо базовий тип (напр. "DefenderDroid" з "DefenderDroid_1.png")
                String baseType = skinFileName.split("_")[0];
                // Повертаємо базове зображення (напр. "defender.png"), яке вже було завантажено
                return droidImages.get(baseType);
            }

            // Якщо скін знайдено, завантажуємо і додаємо в кеш
            Image img = new Image(is);
            droidImages.put(skinFileName, img); // Додаємо новий скін (DefenderDroid_1.png) в кеш
            return img;

        } catch (Exception e) {
            System.out.println("ПОМИЛКА завантаження " + skinFileName);
            e.printStackTrace();
            // У випадку іншої помилки, повертаємо базовий
            return droidImages.get(skinFileName.split("_")[0]);
        }
    }

    // === МЕТОД РОЗМІЩЕННЯ ===

    /**
     * відображення імені над дроїдом та ВІДДЗЕРКАЛЕННЯ для Команди 1
     */
    /**
     * Використовує d.getSkinId() для завантаження зображення
     * та додає droidNameTexts.put
     */
    /**
     * ОНОВЛЕНО: Використовує d.getSkinId() для завантаження зображення
     * та коректно додає всі елементи у мапи.
     */
    private void displayDroidsOnArena(List<Droid> t1, List<Droid> t2) {
        arenaPane.getChildren().clear();
        droidImageViews.clear();
        currentBattleDroids.clear();
        droidHealthBars.clear();
        droidHealthTexts.clear();
        droidNameTexts.clear();

        // === ВІДОБРАЖЕННЯ КОМАНДИ 1 (ЗЛІВА) ===
        for (int i = 0; i < t1.size(); i++) {
            Droid d = t1.get(i);

            // === (!!!) ВИПРАВЛЕНА ЛОГІКА ЗАВАНТАЖЕННЯ СКІНА ===
            String skinId = d.getSkinId();
            Image img;

            if (skinId != null) {
                // Якщо у дроїда є скін (новий дроїд)
                img = loadDroidImage(skinId); // <-- ВИКЛИКАЄМО ВАШ МЕТОД
            } else {
                // Запасний варіант для старих дроїдів (у яких skinId == null)
                img = droidImages.get(d.getClass().getSimpleName());
            }
            // === КІНЕЦЬ ВИПРАВЛЕННЯ ===

            if (img != null) {
                ImageView iv = new ImageView(img);
                iv.setFitHeight(100);
                iv.setFitWidth(100);
                iv.setPreserveRatio(true);

                iv.setScaleX(-1); // Віддзеркалення

                ProgressBar hpBar = new ProgressBar(d.getHp() / (double)d.getMaxHp());
                hpBar.setPrefWidth(100);
                updateHealthBarColor(hpBar, d.getHp(), d.getMaxHp());

                Text hpText = new Text(d.getHp() + " / " + d.getMaxHp());
                hpText.setFont(Font.font("Arial", FontWeight.BOLD, 12));
                hpText.setFill(Color.WHITE);
                hpText.setStroke(Color.BLACK);
                hpText.setStrokeWidth(0.5);

                Text nameText = new Text(d.getName());
                nameText.setFont(Font.font("Arial", FontWeight.BOLD, 14));
                nameText.setFill(Color.YELLOW);
                nameText.setStroke(Color.BLACK);
                nameText.setStrokeWidth(0.5);
                nameText.setWrappingWidth(100);
                nameText.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

                double stackOffset = i * 140;
                AnchorPane.setLeftAnchor(iv, 20.0);
                AnchorPane.setBottomAnchor(iv, 20.0 + stackOffset);

                AnchorPane.setLeftAnchor(hpBar, 20.0);
                AnchorPane.setBottomAnchor(hpBar, 20.0 + 100 + 5 + stackOffset);

                AnchorPane.setLeftAnchor(hpText, 20.0);
                AnchorPane.setBottomAnchor(hpText, 20.0 + 100 + 20 + stackOffset);

                AnchorPane.setLeftAnchor(nameText, 20.0);
                AnchorPane.setBottomAnchor(nameText, 20.0 + 100 + 30 + stackOffset);

                arenaPane.getChildren().addAll(iv, hpBar, hpText, nameText);

                // Додаємо всі елементи в мапи
                droidImageViews.put(d.getName(), iv);
                currentBattleDroids.put(d.getName(), d);
                droidHealthBars.put(d.getName(), hpBar);
                droidHealthTexts.put(d.getName(), hpText);
                droidNameTexts.put(d.getName(), nameText);
            }
        }

        // === ВІДОБРАЖЕННЯ КОМАНДИ 2 (СПРАВА) ===
        for (int i = 0; i < t2.size(); i++) {
            Droid d = t2.get(i);

            // === (!!!) ВИПРАВЛЕНА ЛОГІКА ЗАВАНТАЖЕННЯ СКІНА ===
            String skinId = d.getSkinId();
            Image img;

            if (skinId != null) {
                img = loadDroidImage(skinId); // <-- ВИКЛИКАЄМО ВАШ МЕТОД
            } else {
                img = droidImages.get(d.getClass().getSimpleName());
            }
            // === КІНЕЦЬ ВИПРАВЛЕННЯ ===

            if (img != null) {
                ImageView iv = new ImageView(img);
                iv.setFitHeight(100);
                iv.setFitWidth(100);
                iv.setPreserveRatio(true);

                // (Без віддзеркалення для Команди 2)

                ProgressBar hpBar = new ProgressBar(d.getHp() / (double)d.getMaxHp());
                hpBar.setPrefWidth(100);
                updateHealthBarColor(hpBar, d.getHp(), d.getMaxHp());

                Text hpText = new Text(d.getHp() + " / " + d.getMaxHp());
                hpText.setFont(Font.font("Arial", FontWeight.BOLD, 12));
                hpText.setFill(Color.WHITE);
                hpText.setStroke(Color.BLACK);
                hpText.setStrokeWidth(0.5);

                Text nameText = new Text(d.getName());
                nameText.setFont(Font.font("Arial", FontWeight.BOLD, 14));
                nameText.setFill(Color.YELLOW);
                nameText.setStroke(Color.BLACK);
                nameText.setStrokeWidth(0.5);
                nameText.setWrappingWidth(100);
                nameText.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

                double stackOffset = i * 140;
                AnchorPane.setRightAnchor(iv, 20.0);
                AnchorPane.setBottomAnchor(iv, 20.0 + stackOffset);

                AnchorPane.setRightAnchor(hpBar, 20.0);
                AnchorPane.setBottomAnchor(hpBar, 20.0 + 100 + 5 + stackOffset);

                AnchorPane.setRightAnchor(hpText, 20.0);
                AnchorPane.setBottomAnchor(hpText, 20.0 + 100 + 20 + stackOffset);

                AnchorPane.setRightAnchor(nameText, 20.0);
                AnchorPane.setBottomAnchor(nameText, 20.0 + 100 + 30 + stackOffset);

                arenaPane.getChildren().addAll(iv, hpBar, hpText, nameText);

                // Додаємо всі елементи в мапи
                droidImageViews.put(d.getName(), iv);
                currentBattleDroids.put(d.getName(), d);
                droidHealthBars.put(d.getName(), hpBar);
                droidHealthTexts.put(d.getName(), hpText);
                droidNameTexts.put(d.getName(), nameText);
            }
        }
    }
}