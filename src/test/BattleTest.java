package test;

import main.Battle;
import main.Enemy;
import main.Warrior;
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
}