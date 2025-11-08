package droids;

import java.util.Random;

// штурмовий дроїд
public class AssaultDroid extends Droid {

    private double critChanceBonus = 0.0; // додатковий шанс крит. удару
    private int extraDamage = 0;

    public AssaultDroid(String name) {
       // виклик конструктора батьківського класу
        super(name, 120, 25, 50, 0.75, 5, "Штурмовий дроїд: високий урон, 20% шанс критичного удару (×2)");
    }

    // обрати унікальну особливість
    public void chooseUniqueFeature(int choice) {
        switch (choice) {
            case 1 -> this.extraDamage += 10;
            case 2 -> this.critChanceBonus += 0.1;
            case 3 -> this.maxHealth += 20;
            default -> System.out.println("Невірний вибір.");
        }
    }

    // атака
    @Override
    public void attack(Droid target, StringBuilder log) {
        boolean crit = random.nextDouble() <= 0.2 + critChanceBonus;
        int dmg = damage + extraDamage;
        if (random.nextDouble() <= accuracy) {
            if (crit) dmg *= 2;
            target.takeDamage(dmg);
            log.append(name).append(" атакує ").append(target.getName()).append(" та завдає ").append(dmg).append(" шкоди").append(crit ? " (КРИТИЧНИЙ УДАР!)\n" : ".\n");
        } else {
            log.append(name).append(" промахнувся!\n");
        }
    }

    // особлива здатність
    @Override
    public void applySpecialAbility(Droid ally, Droid enemy, StringBuilder log) {
        // У цього дроїда немає активної здібності, його пасивна здібність (крит) вже в методі attack
    }

    // клони дроїда
    @Override
    public Droid cloneDroid() {
        AssaultDroid clone = new AssaultDroid(this.name);
        clone.critChanceBonus = this.critChanceBonus;
        clone.extraDamage = this.extraDamage;
        clone.health = this.health;
        clone.maxHealth = this.maxHealth;
        copyBaseFieldsTo(clone);
        return clone;
    }
}