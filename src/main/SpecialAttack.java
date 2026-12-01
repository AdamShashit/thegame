package main;

public enum SpecialAttack {
    THUNDER_STRIKE("Thunder Strike"),
    CHAOS_EXPLOSION("Chaos Explosion"),
    VAMPIRE_BITE("Vampire Bite");

    private final String specialAttack;

    SpecialAttack(String specialAttack) {
        this.specialAttack = specialAttack;
    }

    public String getSpecialAttack(){
        return this.specialAttack;
    }
}
