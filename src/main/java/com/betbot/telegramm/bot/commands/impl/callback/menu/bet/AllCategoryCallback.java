package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.events.MessageEvent;
import com.betbot.events.MessageTrackerService;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;


@Component
public class AllCategoryCallback implements Command {
    private ApplicationEventPublisher eventPublisher;
    private LocalizationService localizationService;
    private KeyboardService keyboardService;
    private MessageTrackerService messageTrackerService;

    public AllCategoryCallback(ApplicationEventPublisher eventPublisher, LocalizationService localizationService, KeyboardService keyboardService, MessageTrackerService messageTrackerService) {
        this.eventPublisher = eventPublisher;
        this.localizationService = localizationService;
        this.keyboardService = keyboardService;
        this.messageTrackerService = messageTrackerService;
    }

    @Override
    public boolean canHandle(Update update) {
        if(!update.hasCallbackQuery()) return false;

        String callbackData = update.getCallbackQuery().getData();
        return callbackData.startsWith("menu.category.all");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        Integer messageId = update.getCallbackQuery().getMessage().getMessageId();
        String message = localizationService.getLocalizedMessage(chatId, "menu.category.select");

        Integer lastMessageId = messageTrackerService.getLastMessageId(chatId);

        EditMessageText editMessageText = EditMessageText.builder()
                .chatId(chatId)
                .messageId(lastMessageId)
                .text(message)
                .replyMarkup(keyboardService.categoryMenu(chatId))
                .parseMode("HTML")
                .build();

        eventPublisher.publishEvent(new MessageEvent(this, editMessageText));
    }

    @Override
    public String getCommand() {
      return "CATEGORY";
    }
}
