package main;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class    Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Spelaren skriver sitt eget namn innan karaktären väljs.
        String playerName = "";
        while (playerName.isEmpty()) {
            System.out.println("Enter your name: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            playerName = scanner.nextLine().trim();
            if (playerName.isEmpty()) {
                System.out.println("Please enter a name.");
            }
        }

        // Karaktärerna som spelaren kan välja mellan.
        Mage mage = new Mage("Leon", 80, 80);
        Warrior warrior = new Warrior("James", 100, 100);
        Vampire dio = new Vampire("Dio", 90, 90);

        /*
        Enemy defender1 = new Enemy("Agdemenon the Atrociuos", 150, 150);
        Enemy defender2 = new Enemy("Tengel the Terrible", 125, 125);
        List<Enemy> bosses = new ArrayList<>();
        bosses.add(defender1);
        bosses.add(defender2);
*/


        List<Fighter> heroes = new ArrayList<>();
        heroes.add(mage);
        heroes.add(warrior);
        heroes.add(dio);

        for (Fighter hero : heroes) {
            System.out.println(hero.getFighterInformation() + " class: " + hero.getClass().getSimpleName());
        }

        boolean heroMenu = true;

        while (heroMenu) {
            try {
                System.out.println("Choose a hero: ");

                if (!scanner.hasNextLine()) {
                    return;
                }
                String heroChoice = scanner.nextLine();

                if (heroChoice == null) {
                    return;
                }

                heroChoice = heroChoice.trim();

                if (heroChoice.isEmpty()) {
                    throw new IllegalArgumentException("Type a hero name");
                }

                Fighter chosenFighter = null;

                for (Fighter hero : heroes) {
                    if (hero.getName().equalsIgnoreCase(heroChoice)) {
                        chosenFighter = hero;
                        break;
                    }
                }
                if (chosenFighter != null) {
                    System.out.println(playerName + " has chosen: " + chosenFighter.getFighterInformation());
                    //generateBoss();
                    startGame(chosenFighter, playerName);
                    heroMenu = false;

                } else {
                    throw new NullPointerException("Choose a hero");
                }

            } catch (IllegalArgumentException | NullPointerException e) {
                System.out.println(e.getMessage());
            }
        }

    }

    static void startGame(Fighter hero, String playerName) {
        Enemy enemy = Battle.generateBoss();
        Battle battle = new Battle();
        Fighter winner = battle.play(hero, enemy, () -> chooseAction(hero, enemy));

        if (winner != null) {
            String winnerName = winner == hero ? playerName + " (" + hero.getName() + ")" : winner.getName();
            System.out.println(winnerName + " wins!");
            JOptionPane.showMessageDialog(null, winnerName + " wins!");
        }
    }

    static int chooseAction(Fighter hero, Enemy enemy) {
        Object[] options = {"Attack", "Heal"};
        JPanel panel = new JPanel();
        panel.add(new JLabel(hero.getName() + " HP: " + hero.getHealth()));
        panel.add(new JLabel(enemy.getName() + " HP: " + enemy.getHealth()));
        panel.add(new JLabel("Choose an action"));
        int result = JOptionPane.showOptionDialog(null, panel, "Battle Arena",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, null);
        return result;
    }



      /*  System.out.println(attacker.getFighterInformation());
        System.out.println(defender.getFighterInformation());


        //testing game
        battleService.attack(attacker, defender);
        battleService.attack(defender, attacker);
        battleService.specialAttack(attacker, defender);
        battleService.attack(defender, attacker);
        battleService.heal(attacker);
    }*/
}