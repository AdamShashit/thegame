package test;

import main.BattleService;
import main.Enemy;
import main.Fighter;
import main.Warrior;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BattleServiceTest {

    private BattleService battleService;
    private Fighter attacker;
    private Fighter defender;

    @BeforeEach
    public void setup(){
        battleService  = new BattleService();
        attacker = new Warrior("Sygor", 150, 150);
        defender = new Enemy("remory", 200, 200);

    }

    // Kontrollerar att datorns attack minskar spelarens HP.
    @Test
    void enemyAttackShouldReduceHeroHealth(){
        battleService.enemyAttack(defender, attacker, 1);

        assertTrue(attacker.getHealth() < 150);
    }

    @Test
    void attackShouldNotReduceHealthBelowZero(){
        defender.setHealth(5);

        battleService.attack(attacker, defender);

        assertEquals(0, defender.getHealth());
    }

    @Test
    void specialAttackShouldNotReduceHealthBelowZero(){
        defender.setHealth(5);
        battleService.specialAttack(attacker, defender);
        assertEquals(0, defender.getHealth());
    }

    @Test
    void healingShouldNotSetHealthAboveMaxHealth(){
        attacker.setHealth(145);
        battleService.heal(attacker);
        assertEquals(150, attacker.getHealth());
    }

    @Test
    void healingUsesTheFightersHealValue() {
        Fighter healer = new Warrior("Healer", 50, 100) {
            @Override
            public int heal() {
                return 25;
            }
        };

        battleService.heal(healer);

        assertEquals(75, healer.getHealth());
    }

    @Test
    void enemyCanChooseToHeal() {
        defender.setHealth(180);
        BattleService service = new BattleService(new Random() {
            @Override
            public boolean nextBoolean() { return false; }
        });

        service.enemyTurn(defender, attacker);

        assertEquals(190, defender.getHealth());
        assertEquals(150, attacker.getHealth());
    }

    @Test
    void enemyCanChooseToAttack() {
        BattleService service = new BattleService(new Random() {
            @Override
            public boolean nextBoolean() { return true; }
        });

        service.enemyTurn(defender, attacker);

        assertTrue(attacker.getHealth() < 150);
        assertEquals(200, defender.getHealth());
    }




}
