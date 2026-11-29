package com.betbot.services;

import com.betbot.model.enums.TypeOfBet;
import com.betbot.telegramm.bot.config.AdminProperties;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.ArrayList;
import java.util.List;

@Service
public class KeyboardService {
    private final LocalizationService localizationService;
    private final UserSessionService userSessionService;
    private final AdminProperties admins;


    public KeyboardService(LocalizationService localizationService, UserSessionService userSessionService, AdminProperties admins) {
        this.localizationService = localizationService;
        this.userSessionService = userSessionService;
        this.admins = admins;
    }

    public InlineKeyboardMarkup mainMenu(Long chatId) {
        List<InlineKeyboardRow> keyboard = new ArrayList<>();

        // ===== Строка 1: Профиль + Баланс (главное) =====
        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.profile", "menu.profile")
        ));

        // ===== Строка 3: Ставки (главные действия) =====
        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.makebet", "menu.makebet")
        ));


        // ===== Строка 2: Пополнение баланса (отдельно, на всю ширину) =====

        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.deposit", "menu.deposit")
        ));

        keyboard.add(new InlineKeyboardRow(
                createInlineButtonArgs(chatId, "button.balance", "menu.balance",
                        userSessionService.getBalance(chatId))
        ));


        // ===== Строка 6: Настройки (язык, поддержка) =====
        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.language", "menu.language"),
                createInlineButton(chatId, "button.support", "menu.support"),
                createInlineButton(chatId, "button.profile", "menu.profile")
        ));

        // ===== Админ-панель (только для админов) =====
        if (admins.getAdmins().contains(chatId)) {
            keyboard.add(new InlineKeyboardRow(
                    createInlineButton(chatId, "button.admin", "menu.admin")
            ));
        }

        return new InlineKeyboardMarkup(keyboard);
    }

    private InlineKeyboardButton createInlineButtonArgs(Long chatId, String text, String callbackData, Object args) {
        InlineKeyboardButton button = new InlineKeyboardButton(
                String.format(localizationService.getLocalizedMessage(chatId, text), args)
        );
        button.setCallbackData(callbackData);
        return button;
    }

    private InlineKeyboardButton createInlineButton(Long chatId, String text, String callbackData) {
        InlineKeyboardButton button = new InlineKeyboardButton(
                localizationService.getLocalizedMessage(chatId, text)
        );
        button.setCallbackData(callbackData);
        return button;
    }


    public InlineKeyboardMarkup languageMenu(Long chatId) {
        List<InlineKeyboardRow> keyboard = new ArrayList<>();

        String currentLocale = userSessionService.getLocale(chatId).getLanguage();

        keyboard.add(new InlineKeyboardRow(createLanguageButton(
                chatId, "language.ru", "menu.language.ru", currentLocale.equals("ru"))));
        keyboard.add(new InlineKeyboardRow(createLanguageButton(
                chatId, "language.en", "menu.language.en", currentLocale.equals("en"))));
        keyboard.add(createInlineKeyboardRow(chatId, "button.back", "menu.main"));

        return new InlineKeyboardMarkup(keyboard);
    }

//

    public InlineKeyboardMarkup categoryMenu(Long chatId) {
        List<InlineKeyboardRow> keyboard = new ArrayList<>();
        TypeOfBet[] values = TypeOfBet.values();

        for (int i = 0; i < values.length; i += 2) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            row.add(createInlineButton(chatId, values[i].getTextKey(), values[i].getCallbackData()));
            if (i + 1 < values.length) {
                row.add(createInlineButton(chatId, values[i + 1].getTextKey(), values[i + 1].getCallbackData()));
            }
            keyboard.add(new InlineKeyboardRow(row));
        }

        keyboard.add(createInlineKeyboardRow(chatId, "menu.category.all", "menu.category.all"));
        keyboard.add(createInlineKeyboardRow(chatId, "button.back", "menu.main"));

        return new InlineKeyboardMarkup(keyboard);
    }


    public InlineKeyboardMarkup profileMenu(Long chatId) {
        List<InlineKeyboardRow> keyboard = new ArrayList<>();

        keyboard.add(new InlineKeyboardRow(
                createProfileButton(chatId, "button.profile", "menu.profile.info")
        ));

        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.back", "menu.main")
        ));


        return new InlineKeyboardMarkup(keyboard);
    }

    private InlineKeyboardButton createProfileButton(Long chatId, String textKey, String callbackData) {
        String buttonText = localizationService.getLocalizedMessage(chatId, textKey);

        buttonText = "👤 " + chatId;

        InlineKeyboardButton button = new InlineKeyboardButton(buttonText);
        button.setCallbackData(callbackData);
        return button;
    }


    private InlineKeyboardButton createLanguageButton(Long chatId, String textKey, String callbackData, boolean isSelected) {
        String buttonText = localizationService.getLocalizedMessage(chatId, textKey);
        String current = localizationService.getLocalizedMessage(chatId, "language.current");

        InlineKeyboardButton button = new InlineKeyboardButton(isSelected ? current + buttonText : buttonText);
        button.setCallbackData(callbackData);
        return button;
    }


    private InlineKeyboardRow createInlineKeyboardRow(Long chatId, String key, String callbackData) {
        return new InlineKeyboardRow(createInlineButton(chatId, key, callbackData));
    }

    //adminMenu


}