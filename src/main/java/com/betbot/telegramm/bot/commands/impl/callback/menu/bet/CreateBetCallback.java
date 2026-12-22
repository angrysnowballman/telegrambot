package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.events.MessageEvent;
import com.betbot.events.MessageTrackerService;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class CreateBetCallback implements Command {
    private final KeyboardService keyboardService;
    private final ApplicationEventPublisher eventPublisher;
    private final UserSessionService userSessionService;
    private final MessageTrackerService messageTrackerService;

    public CreateBetCallback(KeyboardService keyboardService, ApplicationEventPublisher applicationEventPublisher, UserSessionService userSessionService, MessageTrackerService messageTrackerService) {
        this.keyboardService = keyboardService;
        this.eventPublisher = applicationEventPublisher;
        this.userSessionService = userSessionService;
        this.messageTrackerService = messageTrackerService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) return false;
        return update.getCallbackQuery().getData().equals("menu.bet.create");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();

        StringBuilder text = new StringBuilder("<b>Выберите вид спорта:</b>\n\n");

        Integer lastMessageId = messageTrackerService.getLastMessageId(chatId);

        EditMessageText sendMessage =  EditMessageText.builder()
                .chatId(chatId)
                .messageId(lastMessageId)
                .text(text.toString())
                .replyMarkup(keyboardService.categoryMenu(chatId))
                .parseMode("HTML")
                .build();



        eventPublisher.publishEvent(new MessageEvent(this, sendMessage));
    }

    @Override
    public String getCommand() {
        return "menu.bet.create";
    }


}
