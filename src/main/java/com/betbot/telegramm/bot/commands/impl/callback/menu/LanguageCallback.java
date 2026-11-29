package com.betbot.telegramm.bot.commands.impl.callback.menu;

import com.betbot.events.MessageEvent;
import com.betbot.services.KeyboardService;
import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.commands.enums.CommandName;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;

public class LanguageCallback implements Command {
    private ApplicationEventPublisher eventPublisher;
    private LocalizationService localizationService;
    private KeyboardService keyboardService;

    public LanguageCallback(ApplicationEventPublisher eventPublisher, LocalizationService localizationService, KeyboardService keyboardService) {
        this.eventPublisher = eventPublisher;
        this.localizationService = localizationService;
        this.keyboardService = keyboardService;
    }

    @Override
    public boolean canHandle(Update update) {
        if(!update.hasCallbackQuery()) return false;

        String callbackData = update.getCallbackQuery().getData();
        return callbackData.startsWith("language");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        Integer messageId = update.getCallbackQuery().getMessage().getMessageId();
        String message = localizationService.getLocalizedMessage(chatId, "language.select");

        EditMessageText editMessageText = EditMessageText.builder()
                .chatId(chatId)
                .messageId(messageId)
                .text(message)
                .replyMarkup(keyboardService.languageMenu(chatId))
                .parseMode("HTML")
                .build();

        eventPublisher.publishEvent(new MessageEvent(this, editMessageText));
    }

    @Override
    public String getCommand() {
      return CommandName.LANGUAGE.getName();
    }
}
