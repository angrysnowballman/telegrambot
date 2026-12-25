package com.betbot.services;

import com.betbot.model.Event;
import com.betbot.model.enums.Category;
import com.betbot.model.enums.Prediction;
import com.betbot.telegramm.bot.config.AdminProperties;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.jspecify.annotations.NonNull;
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

        // Строка 1: Профиль
        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.profile", "menu.profile")
        ));

        // Строка 2: Сделать ставку (отправляет menu.bet.create)
        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.makebet", "menu.bet.create")
        ));

        // Строка 3: Пополнить баланс
        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.deposit", "menu.deposit")
        ));

        // Строка 4: Баланс
        keyboard.add(new InlineKeyboardRow(
                createInlineButtonArgs(chatId, "button.balance", "menu.balance",
                        userSessionService.getBalance(chatId))
        ));

        // Строка 5: Язык + Поддержка
        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.language", "menu.language"),
                createInlineButton(chatId, "button.support", "menu.support")
        ));

        // Админ-панель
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

    public InlineKeyboardButton createInlineButton(Long chatId, String text, String callbackData) {
        InlineKeyboardButton button = new InlineKeyboardButton(
                localizationService.getLocalizedMessage(chatId, text)
        );
        button.setCallbackData(callbackData);
        return button;
    }


    public InlineKeyboardButton createInlineButtonNotLocalazed(Long chatId, String text, String callbackData) {
        InlineKeyboardButton button = new InlineKeyboardButton(
                text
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
        Category[] values = Category.values();

        for (int i = 0; i < values.length; i += 2) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            row.add(createInlineButton(chatId, values[i].getTextKey(), values[i].getCallbackData()));
            if (i + 1 < values.length) {
                row.add(createInlineButton(chatId, values[i + 1].getTextKey(), values[i + 1].getCallbackData()));
            }
            keyboard.add(new InlineKeyboardRow(row));
        }

        keyboard.add(createInlineKeyboardRow(chatId, "menu.category.all", "menu.category.all"));
        keyboard.add(createInlineKeyboardRow(chatId, "button.back", "menu.back"));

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

    public InlineKeyboardMarkup amountInputMenu(Long chatId){
        List<InlineKeyboardRow> keyboard = new ArrayList<>();

        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "amount.input.100", "amount.input.100"),
                createInlineButton(chatId, "amount.input.200", "amount.input.200"),
                createInlineButton(chatId, "amount.input.300", "amount.input.300")
        ));

        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "amount.input.1000", "amount.input.1000"),
                createInlineButton(chatId, "amount.input.2000", "amount.input.2000"),
                createInlineButton(chatId, "amount.input.5000", "amount.input.5000")
        ));

        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "amount.input.10000", "amount.input.10000"),
                createInlineButton(chatId, "amount.input.20000", "amount.input.20000"),
                createInlineButton(chatId, "amount.input.50000", "amount.input.50000")
        ));

        keyboard.add(new InlineKeyboardRow(createInlineKeyboardRow(chatId, "amount.input.other", "amount.input.other")));
        keyboard.add(new InlineKeyboardRow(createInlineKeyboardRow(chatId, "button.back", "menu.main")));
        return new InlineKeyboardMarkup(keyboard);
    }


    private @NonNull InlineKeyboardButton createLanguageButton(Long chatId, String textKey, String callbackData, boolean isSelected) {
        String buttonText = localizationService.getLocalizedMessage(chatId, textKey);
        String current = localizationService.getLocalizedMessage(chatId, "language.current");

        InlineKeyboardButton button = new InlineKeyboardButton(isSelected ? current + buttonText : buttonText);
        button.setCallbackData(callbackData);


        return button;
    }


    private InlineKeyboardRow createInlineKeyboardRow(Long chatId, String key, String callbackData) {
        return new InlineKeyboardRow(createInlineButton(chatId, key, callbackData));
    }

    public InlineKeyboardMarkup backBalanceMenu (Long chatId){
        List<InlineKeyboardRow> keyboard = new ArrayList<>();
        keyboard.add(new InlineKeyboardRow(createInlineButton(chatId, "button.menu.back", "button.menu.balance")));
        return new InlineKeyboardMarkup(keyboard);
    }

    public InlineKeyboardMarkup backBalanceOfPayMenu(Long chatId){
        List<InlineKeyboardRow> keyboard = new ArrayList<>();
        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "payment.method.stars", "payment.method.stars"),
                createInlineButton(chatId, "payment.method.crypto", "payment.method.crypto"),
                createInlineButton(chatId, "payment.method.robokassa", "payment.method.robokassa")
        ));
        keyboard.add(new InlineKeyboardRow(createInlineButton(chatId, "button.menu.back", "button.menu.balance")));
        return new InlineKeyboardMarkup(keyboard);
    }

    public InlineKeyboardMarkup amountAcceptBet(Long chatId){
        List<InlineKeyboardRow> keyboard = new ArrayList<>();
        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.confirm.yes", "button.confirm.yes"),
                createInlineButton(chatId, "button.confirm.no", "button.confirm.no")

        ));
        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.back", "menu.main")
        ));

        return new InlineKeyboardMarkup(keyboard);
    }

    public InlineKeyboardMarkup confirmBetMenu(Long chatId) {
        List<InlineKeyboardRow> keyboard = new ArrayList<>();

        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.confirm.yes", "bet.accept"),
                createInlineButton(chatId, "button.confirm.no", "bet.cancel")
        ));

        return new InlineKeyboardMarkup(keyboard);
    }


    public InlineKeyboardMarkup containMenu(Long chatId) {
        List<InlineKeyboardRow> keyboard = new ArrayList<>();

        keyboard.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.confirm.yes", "bet.accept"),
                createInlineButton(chatId, "button.confirm.no", "bet.cancel")
        ));

        return new InlineKeyboardMarkup(keyboard);
    }

    public InlineKeyboardMarkup eventSelectMenu(Long chatId, List<Prediction> predictions){
        List<InlineKeyboardRow> eventsSelects = new ArrayList<>();
        for(Prediction predict : predictions){
            String key = "category.select." + predict.name();
            eventsSelects.add(new InlineKeyboardRow(
                    createInlineButtonNotLocalazed(chatId, predict.getDescription(), key)
            ));
        }
        eventsSelects.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.back", "match.back")
        ));
        return new InlineKeyboardMarkup(eventsSelects);
    };

    public InlineKeyboardMarkup matchSelect(Long chatId, List<Event> events){
        List<InlineKeyboardRow> eventsSelects = new ArrayList<>();

        for(Event event : events){
            // Используем ID матча (UUID). Он всегда короткий и уникальный.
            String key = "category.match." + event.getId();
            eventsSelects.add(new InlineKeyboardRow(
                    createInlineButtonNotLocalazed(chatId, event.getTitle(), key)
            ));


        }
        eventsSelects.add(new InlineKeyboardRow(
                createInlineButton(chatId, "button.back", "menu.bet.create")
        ));
        return new InlineKeyboardMarkup(eventsSelects);
    };
    //adminMenu


}