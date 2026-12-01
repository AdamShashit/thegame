package main;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.IntSupplier;

public class Battle {

    // Datorn väljer en boss slumpmässigt.
    public static Enemy generateBoss() {
        Enemy defender1 = new Enemy("Lady Dimitrescu", 150, 150);
        Enemy defender2 = new Enemy("Pyramid Head", 125, 125);

        List<Enemy> bosses = new ArrayList<>();
        bosses.add(defender1);
        bosses.add(defender2);

        int index = new Random().nextInt(bosses.size());
        Enemy boss = bosses.get(index);
        System.out.println("Random boss: " + boss.getName());
        return boss;
    }

    // Spelaren och datorn turas om tills någon vinner eller spelaren avslutar matchen.
    public Fighter play(Fighter hero, Enemy enemy, IntSupplier chooseAction) {
        BattleService battleService = new BattleService();

        while (hero.getHealth() > 0 && enemy.getHealth() > 0) {
            int action = chooseAction.getAsInt();
            if (action == -1) {
                return null;
            }

            if (action == 0) {
                battleService.attack(hero, enemy);
            } else if (action == 1) {
                battleService.heal(hero, enemy);
            } else if (action == 2) {
                battleService.specialAttack(hero, enemy);
            } else {
                continue;
            }
            if (enemy.getHealth() > 0) {
                battleService.enemyTurn(enemy, hero);
            }
        }

        return hero.getHealth() > 0 ? hero : enemy;
    }
}