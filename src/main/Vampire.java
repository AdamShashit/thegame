package main;

public class Vampire extends Fighter {

    public Vampire(String name, int health, int maxHealth) {
        super(name, health, maxHealth);
    }

    public int specialAttack(){
        return 20;
    }

    @Override
    public int attack() {
        int min = 10;
        int max = 20;

        return min + (int) (Math.random() * ((max - min) + 1));
    }

    @Override
    public String getFighterType(){
        return CharacterType.HERO.getFighterType();
    }

    @Override
    public int heal() {
        return 10;
    }

    @Override
    public String getSpecialAttack() {
        return SpecialAttack.VAMPIRE_BITE.getSpecialAttack();
    }
}