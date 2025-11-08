package droids;

// берсерк
public class BerserkerDroid extends Droid {

    private double bonusDamage = 1.0;
    private int extraDamage = 0;
    private double lowHpBonus = 0.0;

    public BerserkerDroid(String name) {
        super(name, 90, 20, 40, 0.75, 3, "Берсерк: збільшує шкоду при зниженні HP");
    }

    public void chooseUniqueFeature(int choice) {
        switch (choice) {
            case 1 -> this.extraDamage += 5;
            case 2 -> this.lowHpBonus += 0.1; // +10% шкоди при низькому HP
            case 3 -> this.maxHealth += 20;
            default -> System.out.println("Невірний вибір.");
        }
    }

    @Override
    public void takeDamage(int dmg) {
        super.takeDamage(dmg);
        // +10% до урону за кожні 20 HP втраченого здоров'я
        int lostHP = maxHealth - health;
        bonusDamage = 1.0 + (lostHP / 20) * (0.1 + lowHpBonus);
    }

    // атака
    @Override
    public void attack(Droid target, StringBuilder log) {
        int totalDamage = (int)((damage + extraDamage) * bonusDamage);
        target.takeDamage(totalDamage);
        log.append(this.name).append(" лютує (бонус ").append(String.format("%.1f", bonusDamage)).append("x) та завдає ").append(totalDamage).append(" шкоди!\n");
    }

    // особлива здібність
    @Override
    public void applySpecialAbility(Droid ally, Droid enemy, StringBuilder log) {
        // Пасивна здібність вже врахована в атаці
    }

    // клон дроїда
    @Override
    public Droid cloneDroid() {
        BerserkerDroid clone = new BerserkerDroid(this.name);
        clone.extraDamage = this.extraDamage;
        clone.lowHpBonus = this.lowHpBonus;
        clone.health = this.health;
        clone.maxHealth = this.maxHealth;
        copyBaseFieldsTo(clone);
        return clone;
    }
}