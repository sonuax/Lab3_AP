package battle;

import droids.Droid;
import java.util.ArrayList;
import java.util.List;

// Цей клас ("рушій" бою) відповідає за логіку битви 1-на-1
public class BattleOneOnOne {

    //Статичний метод, що запускає симуляцію бою.
    public static List<String> start(Droid d1, Droid d2) {
        // Ініціалізація логу
        List<String> log = new ArrayList<>();
        log.add("Бій 1 на 1: " + d1.getName() + " vs " + d2.getName());

        int turn = 1;   // Лічильник ходів
        while (d1.isAlive() && d2.isAlive()) {
            log.add("\n--- Хід " + turn + " ---");

            // Створюємо лог для цього ходу
            StringBuilder turnLog = new StringBuilder();

            // Дроїд 1 атакує
            d1.attack(d2, turnLog);
            d1.applySpecialAbility(null, d2, turnLog);
            log.add(turnLog.toString()); // Додаємо всі дії дроїда 1 як один запис

            if (!d2.isAlive()) {
                log.add(d2.getName() + " HP: 0"); // <<< НОВИЙ РЯДОК: Примусово оновлюємо HP до 0 в лозі
                log.add(d2.getName() + " знищено!");
                break;
            }

            // Дроїд 2 атакує
            turnLog = new StringBuilder(); // Очищуємо для дроїда 2
            d2.attack(d1, turnLog);
            d2.applySpecialAbility(null, d1, turnLog);
            log.add(turnLog.toString()); // Додаємо всі дії дроїда 2

            if (!d1.isAlive()) {
                log.add(d1.getName() + " HP: 0"); // <<< НОВИЙ РЯДОК: Примусово оновлюємо HP до 0 в лозі
                log.add(d1.getName() + " знищено!");
                break;
            }
            // Регенерація HP та EN
            d1.regenerate();
            d2.regenerate();

            log.add(d1.getName() + " HP: " + d1.getHp());
            log.add(d2.getName() + " HP: " + d2.getHp());

            turn++;
        }

        // Визначення переможця
        // Після завершення циклу, перевіряємо, хто залишився живим
        String winner = d1.isAlive() ? d1.getName() : d2.getName();
        log.add("\n🏆 Переможець: " + winner + "! 🏆");

        // Повертаємо повний лог бою
        return log;
    }
}