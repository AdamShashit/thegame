package main;

import java.util.Random;

public class BattleService {

    private Random random;

    public BattleService() {
        this(new Random());
    }

    public BattleService(Random random) {
        this.random = random;
    }

    public void attack(Fighter attacker, Fighter defender){
        int damage = attacker.attack() + attacker.getWeapon().getDamageBonus();
        defender.takeDamage(damage);

        if(defender.getHealth() <= 0){
            defender.setHealth(0);
            System.out.println(defender.getName() + " has been defeated");
        }

        printAttackResults(attacker, defender, damage);

    }

    // Datorn använder vanlig attack under sin tur.
    public void enemyAttack(Fighter attacker, Fighter defender, int turnCount){
        attack(attacker, defender);


    }

    // Datorn väljer slumpmässigt mellan attack och heal.
    public void enemyTurn(Fighter enemy, Fighter hero) {
        if (random.nextBoolean()) {
            attack(enemy, hero);
        } else {
            heal(enemy, hero);
        }
    }

    //public boolean specialAttack = false;
    public void specialAttack(Fighter attacker, Fighter defender){
        //specialAttack = true;
        String specialAttack = attacker.getSpecialAttack();
        int damage = attacker.specialAttack();
        defender.takeDamage(damage);
        if (defender.getHealth() == 0) {
            System.out.println(defender.getName() + " has been defeated");
        }
        System.out.println(attacker.getName() + " used  " + specialAttack +
                " and dealt " + damage + " to " + defender.getName());
        System.out.println("Damage: " + damage);
        System.out.println(attacker.getName() + " Hp: " + attacker.getHealth());
        System.out.println(defender.getName() + " Hp: " + defender.getHealth());
    }

    public void heal(Fighter attacker){
        int oldHealth = attacker.getHealth();
        attacker.heal(attacker.heal());
        System.out.println(attacker.getName() + " healed " + (attacker.getHealth() - oldHealth) + " HP. New HP: " + attacker.getHealth());
    }

    public void heal(Fighter attacker, Fighter defender){
        heal(attacker);
        System.out.println(defender.getName() + " Hp: " + defender.getHealth());
    }

    private void printAttackResults(Fighter attacker, Fighter defender, int damage){
        System.out.println(attacker.getName() + " attacked " + defender.getName());
        System.out.println("Damage: " + damage);
        System.out.println(attacker.getName() + " Hp: " + attacker.getHealth());
        System.out.println(defender.getName() + " Hp: " + defender.getHealth());

    }
}
