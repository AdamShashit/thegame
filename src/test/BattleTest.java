package test;

import main.Battle;
import main.Enemy;
import main.Fighter;
import main.Vampire;
import main.Warrior;
import main.Witch;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class BattleTest {

    @Test
    void heroWinsWithoutEnemyAttackingAfterDefeat() {
        Warrior hero = new Warrior("James", 100, 100);
        Enemy enemy = new Enemy("Boss", 1, 1);

        assertSame(hero, new Battle().play(hero, enemy, () -> 0));
        assertEquals(100, hero.getHealth());
        assertEquals(0, enemy.getHealth());
    }

    @Test
    void closingMenuStopsBattle() {
        Warrior hero = new Warrior("James", 100, 100);
        Enemy enemy = new Enemy("Boss", 100, 100);

        assertNull(new Battle().play(hero, enemy, () -> -1));
        assertEquals(100, hero.getHealth());
        assertEquals(100, enemy.getHealth());
    }

    @Test
    void healingUsesTurnWithoutAttackingEnemy() {
        Warrior hero = new Warrior("James", 50, 100);
        Enemy enemy = new Enemy("Boss", 100, 100) {
            @Override
            public int attack() {
                return 0;
            }
        };
        int[] actions = {1, -1};
        int[] index = {0};

        assertNull(new Battle().play(hero, enemy, () -> actions[index[0]++]));
        assertEquals(60, hero.getHealth());
        assertEquals(100, enemy.getHealth());
    }

    @Test
    void everyHeroCanWinWithTheirSpecialAttack() {
        Fighter[] heroes = {
                new Witch("Leon", 80, 80),
                new Warrior("James", 100, 100),
                new Vampire("Dio", 90, 90)
        };

        for (Fighter hero : heroes) {
            Enemy enemy = new Enemy("Boss", 1, 1);
            int[] actions = {2, -1};
            int[] index = {0};

            assertSame(hero, new Battle().play(hero, enemy, () -> actions[index[0]++]));
            assertEquals(0, enemy.getHealth());
        }
    }

    @Test
    void witchAndEnemyUseChaosExplosionWithTheirExistingDamage() {
        Witch witch = new Witch("Leon", 80, 80);
        Enemy enemy = new Enemy("Boss", 100, 100);

        assertEquals("Chaos Explosion", witch.getSpecialAttack());
        assertEquals("Chaos Explosion", enemy.getSpecialAttack());
        assertEquals(25, witch.specialAttack());
        assertEquals(20, enemy.specialAttack());
    }
}