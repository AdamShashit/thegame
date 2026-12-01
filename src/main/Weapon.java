package main;

public enum Weapon {
    DAGGER("Dagger", 3),
    SWORD("Sword", 5),
    AXE("Axe", 8),
    NONE("No weapon", 0);

    private final String name;
    private final int damageBonus;

    Weapon(String name, int damageBonus) {
        this.name = name;
        this.damageBonus = damageBonus;
    }

    public String getName() {
        return name;
    }

    public int getDamageBonus() {
        return damageBonus;
    }
}