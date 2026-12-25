package com.betbot.telegramm.bot.commands.impl.callback.bet.ending;

import com.betbot.events.MessageEvent;
import com.betbot.events.MessageTrackerService;
import com.betbot.services.BetSessionService;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.model.UserState;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class AcceptCallback implements Command {

    private final UserSessionService userSessionService;
    private final BetSessionService betSessionService;
    private final ApplicationEventPublisher eventPublisher;
    private final KeyboardService keyboardService;
    private final MessageTrackerService messageTrackerService;

    public AcceptCallback(UserSessionService userSessionService, BetSessionService betSessionService, ApplicationEventPublisher eventPublisher, KeyboardService keyboardService, MessageTrackerService messageTrackerService) {
        this.userSessionService = userSessionService;
        this.betSessionService = betSessionService;
        this.eventPublisher = eventPublisher;
        this.keyboardService = keyboardService;
        this.messageTrackerService = messageTrackerService;
    }

    @Override
    public boolean canHandle(Update update) {
        return update.hasCallbackQuery() && update.getCallbackQuery().getData().equals("button.confirm.yes");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();

        String text = "Ваша ставка создана";

        Integer lastMessageId = messageTrackerService.getLastMessageId(chatId);

        EditMessageText message = EditMessageText
                .builder()
                .chatId(chatId)
                .messageId(lastMessageId)
                .text(text)
                .replyMarkup(keyboardService.mainMenu(chatId))
                .parseMode("HTML")
                .build();
        userSessionService.setUserState(chatId, UserState.IDLE);
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    @Override
    public String getCommand() {
        return "";
    }
}



