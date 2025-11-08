package main;

import droids.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

// Необхідні імпорти, яких не вистачало
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

// Це кастомний Діалог, який повертає готового Дроїда
public class CreateDroidDialog extends Dialog<Droid> {

    // === НОВЕ ПОЛЕ ===
    // Список існуючих дроїдів, потрібен для вибору скіна
    private final List<Droid> existingDroids;

    // === НОВА МАПА СКІНІВ ===
    private static final Map<String, List<String>> DROID_SKIN_MAP = Map.of(
            "AssaultDroid", List.of("AssaultDroid_1.png", "AssaultDroid_2.png", "AssaultDroid_3.png"),
            "DefenderDroid", List.of("DefenderDroid_1.png", "DefenderDroid_2.png", "DefenderDroid_3.png"),
            "SniperDroid", List.of("SniperDroid_1.png", "SniperDroid_2.png", "SniperDroid_3.png"),
            "HealerDroid", List.of("HealerDroid_1.png", "HealerDroid_2.png", "HealerDroid_3.png"),
            "BerserkerDroid", List.of("BerserkerDroid_1.png", "BerserkerDroid_2.png", "BerserkerDroid_3.png"),
            "EnergyDrainerDroid", List.of("EnergyDrainerDroid_1.png", "EnergyDrainerDroid_2.png", "EnergyDrainerDroid_3.png")
    );

    // Списки унікальних особливостей
    private static final Map<String, List<String>> FEATURES_MAP = Map.of(
            "AssaultDroid", List.of("1. +10 шкоди", "2. +10% шанс крит. удару", "3. +20 HP"),
            "DefenderDroid", List.of("1. +50 HP", "2. +10% захисту", "3. +2 до регенерації"),
            "SniperDroid", List.of("1. +10 шкоди", "2. +10% точності", "3. +15 HP"),
            "HealerDroid", List.of("1. +5 HP при лікуванні", "2. +10 енергії", "3. +20 HP"),
            "BerserkerDroid", List.of("1. +5 шкоди", "2. +10% бонус при низькому HP", "3. +20 HP"),
            "EnergyDrainerDroid", List.of("1. +5 до викачування", "2. +5 до шкоди", "3. +10 енергії")
    );

    private ComboBox<String> typeComboBox;
    private TextField nameField;
    private ComboBox<String> featureComboBox;

    // === КОНСТРУКТОР ===
    public CreateDroidDialog(List<Droid> existingDroids) {
        // Зберігаємо список існуючих дроїдів
        this.existingDroids = existingDroids;

        this.setTitle("Створення нового дроїда");
        this.setHeaderText("Виберіть тип, ім'я та особливість дроїда");

        // Встановлюємо кнопки OK та Cancel
        ButtonType okButtonType = new ButtonType("Створити", ButtonBar.ButtonData.OK_DONE);
        this.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        // Створюємо GridPane
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        // Поле для імені
        nameField = new TextField();
        nameField.setPromptText("Ім'я дроїда");

        // Вибір типу дроїда
        typeComboBox = new ComboBox<>();
        typeComboBox.setItems(FXCollections.observableArrayList(FEATURES_MAP.keySet()));
        typeComboBox.setPromptText("Виберіть тип");

        // Вибір особливості (спочатку порожній)
        featureComboBox = new ComboBox<>();
        featureComboBox.setPromptText("Виберіть особливість");
        featureComboBox.setDisable(true); // Вимкнено, доки не обрано тип

        // Оновлюємо список особливостей при виборі типу
        typeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                featureComboBox.setItems(FXCollections.observableArrayList(FEATURES_MAP.get(newVal)));
                featureComboBox.setDisable(false);
                featureComboBox.getSelectionModel().selectFirst(); // Авто-вибір першої опції
            }
        });

        grid.add(new Label("Тип:"), 0, 0);
        grid.add(typeComboBox, 1, 0);
        grid.add(new Label("Ім'я:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Особливість:"), 0, 2);
        grid.add(featureComboBox, 1, 2);

        this.getDialogPane().setContent(grid);

        // Запит фокусу на поле імені
        Platform.runLater(nameField::requestFocus);

        // === ЛОГІКА СТВОРЕННЯ (КОНВЕРТЕР РЕЗУЛЬТАТУ) ===
        this.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) { // Використовуємо okButtonType
                String type = typeComboBox.getValue();
                String name = nameField.getText();
                // Індекс + 1, оскільки вибір "1." -> індекс 0
                int featureChoice = featureComboBox.getSelectionModel().getSelectedIndex() + 1;

                // Валідація
                if (type == null || name.isEmpty() || featureChoice == 0) {
                    System.out.println("Помилка валідації: не всі поля заповнені.");
                    return null;
                }

                Droid droid = switch (type) {
                    case "AssaultDroid" -> new AssaultDroid(name);
                    case "DefenderDroid" -> new DefenderDroid(name);
                    case "SniperDroid" -> new SniperDroid(name);
                    case "HealerDroid" -> new HealerDroid(name);
                    case "BerserkerDroid" -> new BerserkerDroid(name);
                    case "EnergyDrainerDroid" -> new EnergyDrainerDroid(name);
                    default -> null;
                };

                if (droid != null) {
                    // Викликаємо метод для встановлення особливості
                    if (droid instanceof AssaultDroid ad) ad.chooseUniqueFeature(featureChoice);
                    else if (droid instanceof DefenderDroid dd) dd.chooseUniqueFeature(featureChoice);
                    else if (droid instanceof SniperDroid sd) sd.chooseUniqueFeature(featureChoice);
                    else if (droid instanceof HealerDroid hd) hd.chooseUniqueFeature(featureChoice);
                    else if (droid instanceof BerserkerDroid bd) bd.chooseUniqueFeature(featureChoice);
                    else if (droid instanceof EnergyDrainerDroid ed) ed.chooseUniqueFeature(featureChoice);

                    // === ЛОГІКА ПРИЗНАЧЕННЯ СКІНА ===
                    String skin = getNextAvailableSkin(type);
                    droid.setSkinId(skin);
                }

                return droid;
            }
            return null;
        });
    }

    // === МЕТОД ДЛЯ ВИБОРУ СКІНА ===
    /**
     * Знаходить наступний доступний скін для вказаного типу дроїда.
     * @param droidType тип дроїда (напр. "DefenderDroid")
     * @return ім'я файлу скіна (напр. "DefenderDroid_2.png")
     */
    private String getNextAvailableSkin(String droidType) {
        List<String> possibleSkins = DROID_SKIN_MAP.get(droidType);
        if (possibleSkins == null || possibleSkins.isEmpty()) {
            // Запасний варіант, якщо скіни не визначені
            return droidType + ".png";
        }

        // 1. Знаходимо всі скіни, які ВЖЕ використовуються дроїдами ЦЬОГО типу
        Set<String> usedSkins = existingDroids.stream()
                .filter(d -> d.getClass().getSimpleName().equals(droidType)) // Фільтруємо за типом
                .map(Droid::getSkinId)                                    // Беремо їхні скіни
                .filter(Objects::nonNull)                                 // Ігноруємо тих, у кого скін null
                .collect(Collectors.toSet());

        // 2. Шукаємо перший скін зі списку 'possibleSkins', якого НЕМАЄ в 'usedSkins'
        for (String skin : possibleSkins) {
            if (!usedSkins.contains(skin)) {
                return skin; // Знайшли вільний!
            }
        }

        // 3. Якщо всі скіни зайняті, просто беремо перший зі списку (починаємо "по колу")
        return possibleSkins.get(0);
    }
}