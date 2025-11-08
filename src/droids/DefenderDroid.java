package droids;

// захисник
public class DefenderDroid extends Droid {

    private double extraDamageReduction = 0.0;

    public DefenderDroid(String name) {
        super(name, 150, 15, 40, 0.6, 6, "Захисник: високий HP, отримує менше шкоди");
    }

    public void chooseUniqueFeature(int option) {
        switch (option) {
            case 1 -> {
                this.health += 50;
                this.maxHealth += 50;
                this.description += " (унікальна особливість: +50 HP)";
            }
            case 2 -> {
                this.extraDamageReduction = 0.1;
                this.description += " (унікальна особливість: +10% захисту)";
            }
            case 3 -> {
                this.regen += 2; // Додаємо +2 до базової регенерації
                this.description += " (унікальна особливість: +2 до регенерації)";
            }
            default -> System.out.println("Невірний вибір особливості.");
        }
    }

    // атака
    @Override
    public void attack(Droid target, StringBuilder log) {
        // Використовуємо базову атаку з Droid.java
        super.attack(target, log);
    }

    // завдає шкоди
    @Override
    public void takeDamage(int dmg) {
        // Зменшуємо шкоду на 30% (базово)
        double reduction = 0.7 - extraDamageReduction;
        int reduced = (int) (dmg * reduction);
        super.takeDamage(reduced);
        // Ми не можемо тут писати в лог, бо метод не має доступу до log
        // Це буде невеликим обмеженням
    }

    // особлива здатність
    @Override
    public void applySpecialAbility(Droid ally, Droid enemy, StringBuilder log) {
        // Немає активної здібності
    }

    // клон дроїда
    @Override
    public Droid cloneDroid() {
        DefenderDroid clone = new DefenderDroid(this.name);
        clone.extraDamageReduction = this.extraDamageReduction;
        clone.health = this.health;
        clone.maxHealth = this.maxHealth;
        copyBaseFieldsTo(clone);
        return clone;
    }
}