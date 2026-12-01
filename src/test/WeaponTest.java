package test;

import main.BattleService;
import main.Enemy;
import main.Fighter;
import main.Main;
import main.Weapon;
import org.junit.jupiter.api.Test;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class WeaponTest {

    @Test
    void chooseWeaponReturnsWeaponForEveryMenuOption() {
        assertSame(Weapon.DAGGER, Main.chooseWeapon(new Scanner("1")));
        assertSame(Weapon.SWORD, Main.chooseWeapon(new Scanner("2")));
        assertSame(Weapon.AXE, Main.chooseWeapon(new Scanner("3")));
        assertSame(Weapon.NONE, Main.chooseWeapon(new Scanner("4")));
    }

    @Test
    void invalidChoiceCanBeFollowedByValidChoice() {
        assertSame(Weapon.SWORD, Main.chooseWeapon(new Scanner("invalid\n2")));
    }

    @Test
    void endOfInputReturnsNoWeaponSelection() {
        assertNull(Main.chooseWeapon(new Scanner("")));
    }

    @Test
    void fighterStartsWithoutWeaponBonus() {
        FixedDamageFighter attacker = new FixedDamageFighter();
        Enemy defender = new Enemy("Boss", 100, 100);

        new BattleService().attack(attacker, defender);

        assertSame(Weapon.NONE, attacker.getWeapon());
        assertEquals(90, defender.getHealth());
    }

    @Test
    void selectedWeaponAddsItsBonusToRegularAttack() {
        for (Weapon weapon : Weapon.values()) {
            FixedDamageFighter attacker = new FixedDamageFighter();
            attacker.setWeapon(weapon);
            Enemy defender = new Enemy("Boss", 100, 100);

            new BattleService().attack(attacker, defender);

            assertEquals(90 - weapon.getDamageBonus(), defender.getHealth());
        }
    }

    @Test
    void selectedWeaponDoesNotChangeSpecialAttackDamage() {
        FixedDamageFighter attacker = new FixedDamageFighter();
        attacker.setWeapon(Weapon.AXE);
        Enemy defender = new Enemy("Boss", 100, 100);

        new BattleService().specialAttack(attacker, defender);

        assertEquals(80, defender.getHealth());
    }

    private static class FixedDamageFighter extends Fighter {
        private FixedDamageFighter() {
            super("Hero", 100, 100);
        }

        @Override
        public int heal() {
            return 10;
        }

        @Override
        public int attack() {
            return 10;
        }

        @Override
        public int specialAttack() {
            return 20;
        }

        @Override
        public String getFighterType() {
            return "Test hero";
        }

        @Override
        public String getSpecialAttack() {
            return "Test attack";
        }
    }
}