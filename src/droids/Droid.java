package droids;

import java.io.Serializable;
import java.util.Random;

// Це "креслення" для всіх дроїдів.
// Він АБСТРАКТНИЙ, тобто не можна створити "просто Droid",
// можна створити лише його нащадків (AssaultDroid, DefenderDroid і т.д.).
// Serializable - дозволяє зберігати об'єкти дроїдів у файл (серіалізація)
public abstract class Droid implements Serializable {
    // Унікальний ідентифікатор версії класу для серіалізації
    private static final long serialVersionUID = 1L;

    // --- Поля (Атрибути) ---
    // Всі 'protected' поля бачать цей клас та його нащадки
    protected String name;
    protected int health;
    protected int maxHealth;
    protected int damage;
    protected int energy;
    protected int maxEnergy;
    protected double accuracy; // від 0 до 1
    protected int regen; // регенерація HP
    protected String description;
    protected Random random = new Random();
    private String skinId;

    // --- Конструктор ---
    // Викликається нащадками (через 'super(...)') для встановлення базових статів
    public Droid(String name, int health, int damage, int energy, double accuracy, int regen, String description) {
        this.name = name;
        this.health = this.maxHealth = health;
        this.damage = damage;
        this.energy = this.maxEnergy = energy;
        this.accuracy = accuracy;
        this.regen = regen;
        this.description = description;
    }

    // --- Допоміжний метод для Клонування ---
    // Кожен нащадок викликає цей метод у своєму 'cloneDroid()',
    // щоб скопіювати всі ці базові поля у клон.
    protected void copyBaseFieldsTo(Droid clone) {
        clone.health = this.health;
        clone.maxHealth = this.maxHealth;
        clone.damage = this.damage;
        clone.energy = this.energy;
        clone.maxEnergy = this.maxEnergy;
        clone.accuracy = this.accuracy;
        clone.regen = this.regen;
        clone.description = this.description;
        clone.skinId = this.skinId;
    }

    // Перевірка, чи живий дроїд
    public boolean isAlive() {
        return health > 0;
    }

    // Базовий метод атаки.
    // Нащадки (як AssaultDroid, SniperDroid) можуть його перевизначити (@Override)
    // StringBuilder log - це "збірник" тексту, куди записуються всі події ходу
    public void attack(Droid target, StringBuilder log) {
        // Базова атака
        // Генеруємо випадкове число (напр. 0.7)
        // Якщо воно менше або дорівнює точності (напр. 0.75), то ми влучили
        if (random.nextDouble() <= accuracy) {
            // Влучили. Викликаємо метод отримання шкоди у цілі
            target.takeDamage(damage);
            // Записуємо подію в лог
            log.append(name).append(" атакує ").append(target.name).append(" та завдає ").append(damage).append(" шкоди.\n");
        } else {
            // Промахнулись
            log.append(name).append(" промахнувся!\n");
        }
    }

    // Метод отримання шкоди.
    // (DefenderDroid перевизначає цей метод, щоб отримувати менше шкоди)
    public void takeDamage(int dmg) {
        health -= dmg;
        if (health < 0) health = 0;
    }

    // Метод пасивної регенерації HP в кінці ходу
    public void regenerate() {
        if (regen > 0 && health > 0) {
            health = Math.min(maxHealth, health + regen);
        }
    }

    // Метод для відновлення енергії (використовує EnergyDrainerDroid)
    public void restoreEnergy(int amount) {
        energy = Math.min(maxEnergy, energy + amount);
    }

    // --- Абстрактні Методи ---
    // Вони не мають тіла (коду).
    // змушують КОЖЕН клас-нащадок написати СВІЙ код для цих методів.

    // Змушує нащадків реалізувати свою унікальну здібність
    // (у когось вона активна, у когось пасивна - тоді цей метод буде порожнім)
    public abstract void applySpecialAbility(Droid ally, Droid enemy, StringBuilder log);

    // Змушує нащадків реалізувати метод клонування
    // Це потрібно, щоб у бій йшли копії, а не оригінали дроїдів
    public abstract Droid cloneDroid();

    // Визначає, як дроїд буде виглядати у текстовому списку (напр. у ListView)
    @Override
    public String toString() {
        return name + " | HP: " + health + "/" + maxHealth +
                ", DMG: " + damage +
                ", EN: " + energy + "/" + maxEnergy +
                ", ACC: " + (int)(accuracy * 100) + "%" +
                ", REGEN: " + regen +
                " -> " + description;
    }

    // Геттери
    public String getSkinId() {
        return skinId;
    }

    // Потрібен для CreateDroidDialog, щоб встановити скін при створенні
    public void setSkinId(String skinId) {
        this.skinId = skinId;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getHp() { return health; }
    public int getMaxHp() { return maxHealth; }
    public int getEnergy() { return energy; }
    public int getMaxEnergy() { return maxEnergy; }
}

