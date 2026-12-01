package main;

public interface CombatActions {
    int heal();
    int attack();
    int specialAttack();
    //int takeDamage();
    String getFighterType();
    String getSpecialAttack();
}
