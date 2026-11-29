package com.betbot.model.enums;

public enum ContentOfBet {
    WAIT("Ожидаем результат"),
    // Основные исходы (1X2)
    HOME_WIN("Победа хозяев"),
    DRAW("Ничья"),
    AWAY_WIN("Победа гостей"),

    // Тоталы
    TOTAL_OVER_2_5("Тотал больше 2.5"),
    TOTAL_UNDER_2_5("Тотал меньше 2.5"),

    // Обе забьют
    BOTH_TEAMS_SCORE_YES("Обе команды забьют - Да"),
    BOTH_TEAMS_SCORE_NO("Обе команды забьют - Нет"),

    // Форы
    HANDICAP_HOME_MINUS_1("Фора хозяев -1"),
    HANDICAP_AWAY_PLUS_1("Фора гостей +1"),

    // Статистика
    YELLOW_CARDS_OVER_3_5("Желтые карточки больше 3.5"),
    RED_CARD_YES("Будет удаление - Да");

    private final String description;

    ContentOfBet(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
