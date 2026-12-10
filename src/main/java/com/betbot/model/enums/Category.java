package com.betbot.model.enums;

public enum Category {
    FTB("Футбол",  "category.button.football"),
    BSBL("Баскетбол", "category.button.basketball"),
    TNS("Теннис", "category.button.tennis"),
    HKY("Хоккей", "category.button.hockey"),
    VOL("Волейбол", "category.button.volleyball"),
    CS("CS:GO", "category.button.csgo"),
    DT("Dota 2", "category.button.dota");

    private final String description;
    private final String textKey;

    Category(String description, String textKey) {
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
