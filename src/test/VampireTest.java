package test;

import main.Fighter;
import main.Vampire;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VampireTest {

    @Test
    void vampireHasHealthAndHeroType() {
        Fighter dio = new Vampire("Dio", 90, 90);

        assertTrue(dio instanceof Vampire);
        assertEquals(90, dio.getHealth());
        assertEquals("Hero", dio.getFighterType());
    }

    @Test
    void vampireAttackIsBetween10And20() {
        Vampire dio = new Vampire("Dio", 90, 90);

        for (int i = 0; i < 1000; i++) {
            int damage = dio.attack();
            assertTrue(damage >= 10 && damage <= 20);
        }
    }
}