package utils;

import java.io.IOException;

public class MenuUI {

    private static final String[] OPTIONS = {
            "Створити дроїда",
            "Показати список дроїдів",
            "Бій 1 на 1",
            "Бій команда на команду",
            "Записати останній бій у файл",
            "Відтворити бій з файлу",
            "Зберегти дроїдів у файл",
            "Завантажити дроїдів із файлу",
            "Вийти"
    };

    private static int selected = 0;

    public static int showMainMenu() {
        hideCursor();
        while (true) {
            clearScreen();
            System.out.println("\n\u001B[36m=== МЕНЮ ДРОЇДІВ ===\u001B[0m\n");

            for (int i = 0; i < OPTIONS.length; i++) {
                if (i == selected)
                    System.out.println("\u001B[33m> " + OPTIONS[i] + "\u001B[0m"); // жовте виділення
                else
                    System.out.println("  " + OPTIONS[i]);
            }

            int key = readKey();
            switch (key) {
                case 65 -> { if (selected > 0) selected--; } // ↑
                case 66 -> { if (selected < OPTIONS.length - 1) selected++; } // ↓
                case 10, 13 -> { showCursor(); return selected + 1; } // Enter
            }
        }
    }

    private static int readKey() {
        try {
            int ch = System.in.read();
            if (ch == 27 && System.in.available() >= 2) { // ESC sequence
                System.in.read(); // skip '['
                return System.in.read();
            }
            return ch;
        } catch (IOException e) {
            return -1;
        }
    }

    private static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private static void hideCursor() {
        System.out.print("\033[?25l");
    }

    private static void showCursor() {
        System.out.print("\033[?25h");
    }
}
