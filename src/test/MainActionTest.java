package test;

import main.Enemy;
import main.Main;
import main.Witch;
import org.junit.jupiter.api.Test;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MainActionTest {

    @Test
    void actionMenuReturnsEachAction() {
        Witch hero = new Witch("Leon", 80, 80);
        Enemy enemy = new Enemy("Boss", 100, 100);

        assertEquals(0, Main.chooseAction(new Scanner("1"), hero, enemy));
        assertEquals(1, Main.chooseAction(new Scanner("2"), hero, enemy));
        assertEquals(2, Main.chooseAction(new Scanner("3"), hero, enemy));
    }

    @Test
    void invalidActionCanBeFollowedByValidAction() {
        Witch hero = new Witch("Leon", 80, 80);
        Enemy enemy = new Enemy("Boss", 100, 100);

        assertEquals(2, Main.chooseAction(new Scanner("invalid\n3"), hero, enemy));
    }

    @Test
    void endOfInputCancelsTheAction() {
        Witch hero = new Witch("Leon", 80, 80);
        Enemy enemy = new Enemy("Boss", 100, 100);

        assertEquals(-1, Main.chooseAction(new Scanner(""), hero, enemy));
    }
}