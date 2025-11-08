package droids;

// снайпер
public class SniperDroid extends Droid {

    private double extraAccuracy = 0.0;
    private int extraDamage = 0;

    public SniperDroid(String name) {
        super(name, 80, 30, 50, 0.85, 2, "Снайпер: високий урон, велика точність");
    }

    // вибір унікальної здібності
    public void chooseUniqueFeature(int choice) {
        switch (choice) {
            case 1 -> this.extraDamage += 10;
            case 2 -> this.extraAccuracy += 0.1;
            case 3 -> this.maxHealth += 15;
            default -> System.out.println("Невірний вибір.");
        }
    }

    // атака
    @Override
    public void attack(Droid target, StringBuilder log) {
        int dmg = this.damage + this.extraDamage;
        if (random.nextDouble() <= (this.accuracy + this.extraAccuracy)) {
            target.takeDamage(dmg);
            log.append(this.name).append(" точно влучив і завдає ").append(dmg).append(" шкоди!\n");
        } else {
            log.append(this.name).append(" промахнувся!\n");
        }
    }

    // особлива здатність
    @Override
    public void applySpecialAbility(Droid ally, Droid enemy, StringBuilder log) {
        // Немає активної здібності
    }

    @Override
    public Droid cloneDroid() {
        SniperDroid clone = new SniperDroid(this.name);
        clone.extraAccuracy = this.extraAccuracy;
        clone.extraDamage = this.extraDamage;
        clone.health = this.health;
        clone.maxHealth = this.maxHealth;
        copyBaseFieldsTo(clone);
        return clone;
    }
}