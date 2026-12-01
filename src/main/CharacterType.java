package main;

public enum CharacterType {
    HERO("Hero"),
    ENEMY("Enemy");

    private final String fighterType;

    CharacterType(String fighterType){
        this.fighterType = fighterType;
    }

    public String getFighterType() {
        return fighterType;
    }
}
