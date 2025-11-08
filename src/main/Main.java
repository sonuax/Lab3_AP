package main;

import battle.BattleOneOnOne;
import battle.TeamBattle;
import droids.*;
import utils.FileManager;


import java.util.*;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Droid> droids = new ArrayList<>();
    private static String lastBattleLog = null;

    public static void main_console(String[] args) {
        while (true) {
            System.out.println("\n=== МЕНЮ ===");
            System.out.println("1. Створити дроїда");
            System.out.println("2. Показати список дроїдів");
            System.out.println("3. Бій 1 на 1");
            System.out.println("4. Бій команда на команду");
            System.out.println("5. Записати останній бій у файл");
            System.out.println("6. Відтворити бій з файлу");
            System.out.println("7. Зберегти дроїдів у файл");
            System.out.println("8. Завантажити дроїдів із файлу");
            System.out.println("9. Вийти");
            System.out.print("Ваш вибір: ");

            int choice = inputInt();
            switch (choice) {
                case 1 -> createDroid();
                case 2 -> showDroids();
                case 3 -> battleOneOnOne();
                case 4 -> teamBattle();
                case 5 -> saveBattleToFile();
                case 6 -> FileManager.read();
                case 7 -> saveDroidsToFile();
                case 8 -> loadDroidsFromFile();
                case 9 -> {
                    System.out.println("Вихід з програми...");
                    return;
                }
                default -> System.out.println("Невірний вибір, спробуйте ще раз.");
            }
        }
    }

    // ================== Збереження дроїдів у файл ==================
    private static void saveDroidsToFile() {
        if (droids.isEmpty()) {
            System.out.println("Немає дроїдів для збереження!");
            return;
        }
        boolean success = FileManager.saveDroids(droids);
        if (success) {
            System.out.println("Дроїди успішно збережено у файл.");
        } else {
            System.out.println("Помилка при збереженні дроїдів.");
        }
    }

    // ================== Завантаження дроїдів із файлу ==================
    private static void loadDroidsFromFile() {
        List<Droid> loaded = FileManager.loadDroids();
        if (loaded != null && !loaded.isEmpty()) {
            droids.addAll(loaded);
            System.out.println("Завантажено " + loaded.size() + " дроїдів із файлу.");
        } else {
            System.out.println("Файл порожній або помилка при завантаженні.");
        }
    }

    // ================== Створення дроїда ==================
    private static void createDroid() {
        System.out.println("\nОберіть тип дроїда:");
        System.out.println("1. AssaultDroid – штурмовий (високий урон, 20% шанс критичного удару)");
        System.out.println("2. DefenderDroid – захисник (високе HP, отримує менше шкоди)");
        System.out.println("3. SniperDroid – снайпер (сильний удар, висока точність)");
        System.out.println("4. HealerDroid – медик (лікує союзників)");
        System.out.println("5. BerserkerDroid – берсерк (збільшує шкоду при низькому HP)");
        System.out.println("6. EnergyDrainerDroid – вампір енергії (забирає енергію у ворога)");

        System.out.print("Ваш вибір: ");
        int type = inputInt();

        System.out.print("Введіть ім'я дроїда (має бути унікальним): ");
        String name = scanner.next();

        Droid droid = switch (type) {
            case 1 -> new AssaultDroid(name);
            case 2 -> new DefenderDroid(name);
            case 3 -> new SniperDroid(name);
            case 4 -> new HealerDroid(name);
            case 5 -> new BerserkerDroid(name);
            case 6 -> new EnergyDrainerDroid(name);
            default -> null;
        };

        if (droid != null) {
            // === Запит на вибір унікальної особливості ===
            System.out.println("\nОберіть одну унікальну особливість:");
            switch (type) {
                case 1 -> System.out.println("1. +10 шкоди  \n2. +10% шанс крит. удару  \n3. +20 HP");
                case 2 -> System.out.println("1. +50 HP  \n2. додаткове зменшення шкоди 10%  \n3. +2 до регенерації");
                case 3 -> System.out.println("1. +10 шкоди  \n2. +10% точності  \n3. +15 HP");
                case 4 -> System.out.println("1. +5 HP при лікуванні  \n2. +10 енергії  \n3. +20 HP");
                case 5 -> System.out.println("1. +5 шкоди  \n2. +10% бонус при низькому HP  \n3. +20 HP");
                case 6 -> System.out.println("1. +5 до крадіжки енергії  \n2. +5 шкоди  \n3. +10 до макс. енергії");
            }
            System.out.print("Ваш вибір (1-3): ");
            int featureChoice = inputInt();

            // Викликаємо метод для встановлення особливості
            if (droid instanceof AssaultDroid ad) ad.chooseUniqueFeature(featureChoice);
            else if (droid instanceof DefenderDroid dd) dd.chooseUniqueFeature(featureChoice);
            else if (droid instanceof SniperDroid sd) sd.chooseUniqueFeature(featureChoice);
            else if (droid instanceof HealerDroid hd) hd.chooseUniqueFeature(featureChoice);
            else if (droid instanceof BerserkerDroid bd) bd.chooseUniqueFeature(featureChoice);
            else if (droid instanceof EnergyDrainerDroid ed) ed.chooseUniqueFeature(featureChoice);

            droids.add(droid);
            System.out.println("Дроїда створено: " + droid);
            System.out.println("Опис: " + droid.getDescription());
        } else {
            System.out.println("Невірний тип.");
        }
    }


    // ================== Показати список ==================
    private static void showDroids() {
        if (droids.isEmpty()) {
            System.out.println("Список дроїдів порожній.");
            return;
        }
        System.out.println("\n=== Список дроїдів ===");
        droids.forEach(System.out::println);
    }

    // ================== Бій 1 на 1 ==================
    private static void battleOneOnOne() {
        if (droids.size() < 2) {
            System.out.println("Потрібно щонайменше 2 дроїди!");
            return;
        }

        System.out.print("Оберіть спосіб вибору (1 - вручну, 2 - випадково): ");
        int mode = inputInt();

        Droid d1, d2;

        if (mode == 1) {
            d1 = chooseDroidByName("Введіть ім'я першого дроїда: ");
            while (true) {
                d2 = chooseDroidByName("Введіть ім'я другого дроїда: ");
                if (d2 != d1) break; // якщо це не той самий дроїд, виходимо
                System.out.println("Дроїд вже вибрано. Оберіть іншого.");
            }
        } else {
            Random rand = new Random();
            d1 = droids.get(rand.nextInt(droids.size()));
            do {
                d2 = droids.get(rand.nextInt(droids.size()));
            } while (d1 == d2);
            System.out.println("Випадковий вибір: " + d1.getName() + " vs " + d2.getName());
        }

       // lastBattleLog = BattleOneOnOne.start(cloneDroid(d1), cloneDroid(d2));
        System.out.println(lastBattleLog);
    }

    // ================== Командний бій ==================
    private static void teamBattle() {
        if (droids.size() < 2) {
            System.out.println("Потрібно щонайменше 2 дроїди!");
            return;
        }

        List<Droid> team1 = new ArrayList<>();
        List<Droid> team2 = new ArrayList<>();
        System.out.print("Оберіть спосіб формування команд (1 - вручну, 2 - автоматично): ");
        int mode = inputInt();

        if (mode == 1) {
            team1 = chooseTeamManually("Команда 1");
            team2 = chooseTeamManually("Команда 2");
        } else { // автоматично без повторів
            List<Droid> available = new ArrayList<>(droids);
            Random rand = new Random();

            // формуємо команду 1 (максимум 3)
            for (int i = 0; i < 3 && !available.isEmpty(); i++) {
                Droid d = available.remove(rand.nextInt(available.size()));
                team1.add(d);
            }

            // формуємо команду 2 (максимум 3)
            for (int i = 0; i < 3 && !available.isEmpty(); i++) {
                Droid d = available.remove(rand.nextInt(available.size()));
                team2.add(d);
            }

            System.out.println("Команди сформовано автоматично.");
            System.out.println("Команда 1: " + team1);
            System.out.println("Команда 2: " + team2);
        }

       // lastBattleLog = TeamBattle.start(cloneTeam(team1), cloneTeam(team2));
        System.out.println(lastBattleLog);
    }

    // ================== Збереження бою ==================
    private static void saveBattleToFile() {
        if (lastBattleLog == null) {
            System.out.println("Немає бою для збереження!");
        } else {
            FileManager.save(lastBattleLog);
            System.out.println("Бій збережено у файл.");
        }
    }

    // ================== Вибір дроїда за іменем ==================
    private static Droid chooseDroidByName(String message) {
        System.out.print(message);
        while (true) {
            String name = scanner.next();
            for (Droid d : droids) {
                if (d.getName().equals(name)) return d;
            }
            System.out.print("Не знайдено. Спробуйте ще: ");
        }
    }

    // ================== Вибір команди вручну ==================
    private static List<Droid> chooseTeamManually(String teamName) {
        System.out.println("\n=== Формування: " + teamName + " (максимум 3) ===");
        List<Droid> team = new ArrayList<>();
        while (team.size() < 3) {
            System.out.print("Введіть ім'я дроїда (або 'stop' для завершення): ");
            String name = scanner.next();
            if (name.equalsIgnoreCase("stop")) break;
            for (Droid d : droids) {
                if (d.getName().equals(name)) {
                    team.add(d);
                    System.out.println("Додано: " + d.getName());
                    break;
                }
            }
        }
        return team;
    }
/*
    // ================== Вибір команди автоматично ==================
    private static List<Droid> chooseTeamAuto() {
        List<Droid> team = new ArrayList<>();
        Random rand = new Random();
        List<Droid> available = new ArrayList<>(droids);
        available.removeAll(team1); // виключаємо дроїдів, які вже у іншій команді
        for (int i = 0; i < 3 && !available.isEmpty(); i++) {
            Droid d = available.remove(rand.nextInt(available.size()));
            team.add(d);
        }
        return team;
    } */

    // ================== Клон дроїда (поліморфний) ==================
    private static Droid cloneDroid(Droid d) {
        return d.cloneDroid();
    }

    private static List<Droid> cloneTeam(List<Droid> team) {
        List<Droid> newTeam = new ArrayList<>();
        for (Droid d : team) newTeam.add(cloneDroid(d));
        return newTeam;
    }

    // ================== Читання числа ==================
    private static int inputInt() {
        while (!scanner.hasNextInt()) {
            System.out.print("Введіть число: ");
            scanner.next();
        }
        return scanner.nextInt();
    }
}

