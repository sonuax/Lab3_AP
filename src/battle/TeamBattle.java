package battle;

import droids.Droid;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class TeamBattle {

    public static List<String> start(List<Droid> team1, List<Droid> team2) {
        // Створюємо головний лог бою
        List<String> log = new ArrayList<>();
        log.add("Бій Команда на Команду!");

        int turn = 1; // Лічильник раундів
        int maxRounds = 50; // Запобіжник від нескінченних боїв
        Random rand = new Random(); // Генератор випадкових чисел для вибору цілей

        // Головний цикл бою
        while (team1.stream().anyMatch(Droid::isAlive) &&
                team2.stream().anyMatch(Droid::isAlive) &&
                turn <= maxRounds) {

            log.add("\n--- Хід " + turn + " ---");

            // === Хід команди 1 ===
            log.add("→ Команда 1 атакує!"); // Додаємо як окремий рядок

            // Отримуємо копію списку живих, оскільки він може змінитися
            List<Droid> aliveTeam1 = team1.stream().filter(Droid::isAlive).collect(Collectors.toList());

            for (Droid d1 : aliveTeam1) {
                // Якщо дроїда d1 вбили контр-атакою
                if (!d1.isAlive()) continue;

                // Отримуємо свіжий список живих цілей
                List<Droid> aliveTeam2 = team2.stream().filter(Droid::isAlive).collect(Collectors.toList());
                if (aliveTeam2.isEmpty()) break; // Якщо цілей немає, команда завершує хід

                // Вибір цілі та союзника (для хілера)
                Droid target = aliveTeam2.get(rand.nextInt(aliveTeam2.size()));
                Droid ally = (aliveTeam1.size() > 1) ? aliveTeam1.get(rand.nextInt(aliveTeam1.size())) : d1;

                // Створюємо StringBuilder ТІЛЬКИ для ДІЙ ОДНОГО дроїда
                StringBuilder singleTurnLog = new StringBuilder();
                boolean targetWasAlive = target.isAlive(); // Запам'ятовуємо, чи була ціль жива

                // Дроїд виконує дії, які записуються у singleTurnLog
                d1.attack(target, singleTurnLog);
                d1.applySpecialAbility(ally, target, singleTurnLog);

                // Додаємо дії ОДНОГО дроїда як ОДИН рядок у головний лог
                log.add(singleTurnLog.toString());

                // ПЕРЕВІРКА СМЕРТІ:
                // Якщо ціль була жива, А ЗАРАЗ мертва, значить, d1 її вбив
                if (targetWasAlive && !target.isAlive()) {
                    // Додаємо рядки про смерть окремо (це важливо для анімації)
                    log.add(target.getName() + " HP: 0");
                    log.add(target.getName() + " знищено!");
                }
            }

            // Перевірка, чи не перемогла команда 1 до ходу команди 2
            if (team2.stream().noneMatch(Droid::isAlive)) break;

            // === Хід команди 2 ===
            log.add("← Команда 2 атакує!"); // Окремий рядок

            List<Droid> aliveTeam2 = team2.stream().filter(Droid::isAlive).collect(Collectors.toList());

            for (Droid d2 : aliveTeam2) {
                if (!d2.isAlive()) continue;

                List<Droid> aliveTeam1_targets = team1.stream().filter(Droid::isAlive).collect(Collectors.toList());
                if (aliveTeam1_targets.isEmpty()) break;

                Droid target = aliveTeam1_targets.get(rand.nextInt(aliveTeam1_targets.size()));
                Droid ally = (aliveTeam2.size() > 1) ? aliveTeam2.get(rand.nextInt(aliveTeam2.size())) : d2;

                StringBuilder singleTurnLog = new StringBuilder();
                boolean targetWasAlive = target.isAlive();

                d2.attack(target, singleTurnLog);
                d2.applySpecialAbility(ally, target, singleTurnLog);

                // Додаємо дії d2 як окремий рядок
                log.add(singleTurnLog.toString());

                // Перевірка смерті
                if (targetWasAlive && !target.isAlive()) {
                    log.add(target.getName() + " HP: 0");
                    log.add(target.getName() + " знищено!");
                }
            }

            // Перевірка, чи не перемогла команда 2 до регенерації
            if (team1.stream().noneMatch(Droid::isAlive)) break;


            // === Фаза Регенерації ===
            team1.forEach(Droid::regenerate);
            team2.forEach(Droid::regenerate);

            // === Додаємо в лог поточне HP (кожен запис HP окремим рядком) ===
            log.add("--- HP Команди 1 ---");
            for (Droid d : team1) {
                if (d.isAlive()) log.add(d.getName() + " HP: " + d.getHp());
            }
            log.add("--- HP Команди 2 ---");
            for (Droid d : team2) {
                if (d.isAlive()) log.add(d.getName() + " HP: " + d.getHp());
            }

            turn++;
        }

        // === Визначення переможця ===
        if (team1.stream().anyMatch(Droid::isAlive) && team2.stream().noneMatch(Droid::isAlive)) {
            log.add("\n🏆 Перемогла Команда 1! 🏆");
        } else if (team1.stream().noneMatch(Droid::isAlive) && team2.stream().anyMatch(Droid::isAlive)) {
            log.add("\n🏆 Перемогла Команда 2! 🏆");
        } else {
            log.add("\n⚔️ Бій завершився внічию! ⚔️");
        }

        return log;
    }
}