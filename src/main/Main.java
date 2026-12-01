package main;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class    Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        displayMatchHistory();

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
        Witch witch = new Witch("Leon", 80, 80);
        Warrior warrior = new Warrior("James", 100, 100);
        Vampire dio = new Vampire("Dio", 90, 90);

        /*
        Enemy defender1 = new Enemy("Lady Dimitrescu", 150, 150);
        Enemy defender2 = new Enemy("Pyramid Head", 125, 125);
        List<Enemy> bosses = new ArrayList<>();
        bosses.add(defender1);
        bosses.add(defender2);
*/


        List<Fighter> heroes = new ArrayList<>();
        heroes.add(witch);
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
                    Weapon chosenWeapon = chooseWeapon(scanner);
                    if (chosenWeapon == null) {
                        return;
                    }
                    chosenFighter.setWeapon(chosenWeapon);
                    System.out.println(playerName + " has chosen: " + chosenFighter.getFighterInformation());
                    //generateBoss();
                    startGame(chosenFighter, playerName, scanner);
                    heroMenu = false;

                } else {
                    throw new NullPointerException("Choose a hero");
                }

            } catch (IllegalArgumentException | NullPointerException e) {
                System.out.println(e.getMessage());
            }
        }

    }

    public static Weapon chooseWeapon(Scanner scanner) {
        while (true) {
            System.out.println("Choose a weapon:");
            System.out.println("1. Dagger (+3 damage)");
            System.out.println("2. Sword (+5 damage)");
            System.out.println("3. Axe (+8 damage)");
            System.out.println("4. No weapon (+0 damage)");

            if (!scanner.hasNextLine()) {
                return null;
            }

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    return Weapon.DAGGER;
                case "2":
                    return Weapon.SWORD;
                case "3":
                    return Weapon.AXE;
                case "4":
                    return Weapon.NONE;
                default:
                    System.out.println("Invalid choice. Choose a weapon from 1 to 4.");
            }
        }
    }

    static void startGame(Fighter hero, String playerName, Scanner scanner) {
        Enemy enemy = Battle.generateBoss();
        Battle battle = new Battle();
        Fighter winner = battle.play(hero, enemy, () -> chooseAction(scanner, hero, enemy));

        if (winner != null) {
            String winnerName = winner == hero ? playerName + " (" + hero.getName() + ")" : winner.getName();
            System.out.println(winnerName + " wins!");
            try {
                new MatchClient("127.0.0.1", MatchServer.DEFAULT_PORT)
                        .sendResult(playerName, hero.getName(), enemy.getName(), winnerName);
                System.out.println("Match result sent to the server.");
            } catch (IOException e) {
                System.out.println("Could not save match result on the server: " + e.getMessage());
            }
        }
    }

    private static void displayMatchHistory() {
        System.out.println("Previous match history:");
        try {
            List<String> history = new MatchClient("127.0.0.1", MatchServer.DEFAULT_PORT).getHistory();
            if (history.isEmpty()) {
                System.out.println("No matches have been saved yet.");
                return;
            }
            for (String result : history) {
                System.out.println(result);
            }
        } catch (IOException e) {
            System.out.println("Could not load match history: " + e.getMessage());
        }
    }

    public static int chooseAction(Scanner scanner, Fighter hero, Enemy enemy) {
        while (true) {
            System.out.println("\n" + hero.getName() + " HP: " + hero.getHealth());
            System.out.println("Weapon: " + hero.getWeapon().getName() +
                    " (" + hero.getWeapon().getDamageBonus() + " bonus damage)");
            System.out.println(enemy.getName() + " HP: " + enemy.getHealth());
            System.out.println("Choose an action:");
            System.out.println("1. Attack");
            System.out.println("2. Heal");
            System.out.println("3. " + hero.getSpecialAttack() + " (special attack)");

            if (!scanner.hasNextLine()) {
                return -1;
            }

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    return 0;
                case "2":
                    return 1;
                case "3":
                    return 2;
                default:
                    System.out.println("Invalid choice. Choose an action from 1 to 3.");
            }
        }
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