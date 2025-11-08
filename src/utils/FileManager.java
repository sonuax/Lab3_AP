package utils;

import droids.Droid;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    //  public, щоб DroidBattleApp міг бачити ім'я файлу
    public static final String BATTLE_LOG_FILE = "battle_log.txt";
    private static final String DROID_FILE = "droids.dat"; // файл для збереження дроїдів

    public static void save(String text) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BATTLE_LOG_FILE))) {
            pw.print(text);
        } catch (IOException e) {
            System.out.println("Помилка запису!");
        }
    }

    /**
     * Цей метод залишається для консольної версії (Main.java)
     */
    public static void read() {
        try (BufferedReader br = new BufferedReader(new FileReader(BATTLE_LOG_FILE))) {
            br.lines().forEach(System.out::println);
        } catch (IOException e) {
            System.out.println("Файл не знайдено!");
        }
    }

    /**
     * Читає лог та повертає список для GUI (DroidBattleApp.java)
     */
    public static List<String> readBattleLog() {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(BATTLE_LOG_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("Файл не знайдено або помилка читання!");
            // Повертаємо порожній список у разі помилки
        }
        return lines;
    }


    // === Збереження дроїдів ===
    public static boolean saveDroids(List<Droid> droids) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DROID_FILE))) {
            oos.writeObject(droids);
            return true;
        } catch (IOException e) {
            System.out.println("Помилка при збереженні дроїдів!");
            return false;
        }
    }

    // === Завантаження дроїдів ===
    public static List<Droid> loadDroids() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DROID_FILE))) {
            return (List<Droid>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Помилка завантаження дроїдів! Файл не знайдено або пошкоджено.");
            return new ArrayList<>(); // Повертаємо порожній список
        }
    }
}