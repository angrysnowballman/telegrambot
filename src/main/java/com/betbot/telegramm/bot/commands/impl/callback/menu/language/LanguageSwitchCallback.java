package com.betbot.telegramm.bot.commands.impl.callback.menu.language;

import com.betbot.events.MessageEvent;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.commands.enums.CommandName;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Locale;

@Component
public class LanguageSwitchCallback implements Command {

    private final String LANG_RU = "menu.language.ru";
    private final String LANG_EN = "menu.language.en";

    private final ApplicationEventPublisher applicationEventPublisher;
    private final LocalizationService localizationService;
    private final UserSessionService userSessionService;
    private final KeyboardService keyboardService;

    public LanguageSwitchCallback(ApplicationEventPublisher applicationEventPublisher, LocalizationService localizationService, UserSessionService userSessionService, KeyboardService keyboardService) {
        this.applicationEventPublisher = applicationEventPublisher;
        this.localizationService = localizationService;
        this.userSessionService = userSessionService;
        this.keyboardService = keyboardService;
    }

    @Override
    public boolean canHandle(Update update) {
        if(!update.hasCallbackQuery()) return false;

        String callbackData = update.getCallbackQuery().getData();
        return callbackData.startsWith("menu.language");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        Integer messageId = update.getCallbackQuery().getMessage().getMessageId();
        String callbackData = update.getCallbackQuery().getData();

        if(callbackData.equals(LANG_RU)){
            userSessionService.setLocale(chatId, Locale.forLanguageTag("ru-RU"));
        } else if (callbackData.equals(LANG_EN)) {
            userSessionService.setLocale(chatId, Locale.ENGLISH);
        }

        String successMessage = localizationService.getLocalizedMessage(chatId, "language.switched");


        EditMessageText editMessage = EditMessageText.builder()
                .chatId(chatId)
                .messageId(messageId)
                .text(successMessage)
                .replyMarkup(keyboardService.languageMenu(chatId))
                .parseMode("HTML")
                .build();

        applicationEventPublisher.publishEvent(new MessageEvent(this, editMessage));
    }



    @Override
    public String getCommand() {
        return CommandName.LANGUAGE.getName();
    }
}
