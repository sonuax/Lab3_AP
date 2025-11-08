package droids;

// медик
public class HealerDroid extends Droid {

    private int extraHealing = 0;

    public HealerDroid(String name) {
        super(name, 100, 10, 60, 0.7, 4, "Медик: лікує союзника на 15 HP");
    }

    public void chooseUniqueFeature(int choice) {
        switch (choice) {
            case 1 -> this.extraHealing += 5;
            case 2 -> this.maxEnergy += 10;
            case 3 -> this.maxHealth += 20;
            default -> System.out.println("Невірний вибір.");
        }
    }

    // атака
    @Override
    public void attack(Droid target, StringBuilder log) {
        // Використовує базову атаку
        super.attack(target, log);
    }

    // особливість дроїда
    @Override
    public void applySpecialAbility(Droid ally, Droid enemy, StringBuilder log) {
        if (ally != null && ally.isAlive() && this.energy >= 10) {
            int healAmount = 15 + extraHealing;
            ally.health = Math.min(ally.maxHealth, ally.health + healAmount);
            this.energy -= 10; // Витрата енергії на лікування
            log.append(this.name).append(" лікує ").append(ally.name).append(" на ").append(healAmount).append(" HP!\n");
        } else if (this.energy < 10) {
            log.append(this.name).append(" хотів полікувати, але не вистачило енергії.\n");
        }
    }

    @Override
    public Droid cloneDroid() {
        HealerDroid clone = new HealerDroid(this.name);
        clone.extraHealing = this.extraHealing;
        clone.health = this.health;
        clone.maxHealth = this.maxHealth;
        clone.maxEnergy = this.maxEnergy;
        copyBaseFieldsTo(clone);
        return clone;
    }
}