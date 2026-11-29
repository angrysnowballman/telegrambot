package com.betbot.model.enums;

public enum TypeOfBet {
    FOOTBALL("Футбол",  "category.button.football"),
    BASKETBALL("Баскетбол", "category.button.basketball"),
    TENNIS("Теннис", "category.button.tennis"),
    HOCKEY("Хоккей", "category.button.hockey"),
    VOLLEYBALL("Волейбол", "category.button.volleyball"),
    CSGO("CS:GO", "category.button.csgo"),
    DOTA("Dota 2", "category.button.dota");

    private final String description;
    private final String textKey;

    TypeOfBet(String description, String textKey) {
        this.description = description;
        this.textKey = textKey;
    }

    public String getDescription() {
        return description;
    }
    public String getTextKey() { return textKey; }

    public String getCallbackData() {
        return "category.button." + name().toLowerCase();
    }
}
