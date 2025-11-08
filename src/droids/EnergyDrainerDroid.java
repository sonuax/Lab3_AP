package droids;

// вампір/викрадач енергії
public class EnergyDrainerDroid extends Droid {

    private int extraDrain = 0;
    private int extraDamage = 0;

    public EnergyDrainerDroid(String name) {
        super(name, 85, 15, 50, 0.8, 2, "Енергодрейнер: краде енергію у ворога");
    }

    public void chooseUniqueFeature(int choice) {
        switch (choice) {
            case 1 -> this.extraDrain += 5;
            case 2 -> this.extraDamage += 5;
            case 3 -> this.maxEnergy += 10;
            default -> System.out.println("Невірний вибір.");
        }
    }

    // атака
    @Override
    public void attack(Droid target, StringBuilder log) {
        // Використовуємо базову атаку, але з екстра шкодою
        this.damage += this.extraDamage;
        super.attack(target, log);
        this.damage -= this.extraDamage; // повертаємо назад
    }

    // особлива здатність
    @Override
    public void applySpecialAbility(Droid ally, Droid enemy, StringBuilder log) {
        if (enemy != null && enemy.isAlive() && this.energy >= 5) {
            int drained = Math.min(10 + extraDrain, enemy.getEnergy());
            enemy.restoreEnergy(-drained); // Забираємо енергію
            this.restoreEnergy(drained);   // Додаємо собі
            this.energy -= 5; // Вартість здібності
            log.append(this.name).append(" краде ").append(drained).append(" енергії у ").append(enemy.getName()).append("!\n");
        }
    }

    @Override
    public Droid cloneDroid() {
        EnergyDrainerDroid clone = new EnergyDrainerDroid(this.name);
        clone.extraDrain = this.extraDrain;
        clone.extraDamage = this.extraDamage;
        clone.health = this.health;
        clone.maxHealth = this.maxHealth;
        clone.maxEnergy = this.maxEnergy;
        copyBaseFieldsTo(clone);
        return clone;
    }
}