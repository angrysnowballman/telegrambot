package com.betbot.model.enums;

public enum Prediction {

    // Основные исходы (1X2)
    DW("Ничья"),
    HW("Победа хозяев"),
    AW("Победа гостей"),

    // Тоталы


    // Обе забьют
    B_YES("Обе команды забьют - Да"),
    B_NO("Обе команды забьют - Нет");

    // Форы
//    HANDICAP_HOME_MINUS_1("Фора хозяев -1"),
//    HANDICAP_AWAY_PLUS_1("Фора гостей +1"),

    // Статистика
//    YELLOW_CARDS_OVER_3_5("Желтые карточки больше 3.5"),
//    RED_CARD_YES("Будет удаление - Да");

    private final String description;

    Prediction(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }


}
