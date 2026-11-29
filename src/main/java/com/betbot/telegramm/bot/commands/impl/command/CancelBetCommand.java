package com.betbot.telegramm.bot.commands.impl.command;

import com.betbot.events.MessageEvent;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.commands.enums.CommandName;
import com.betbot.telegramm.bot.model.UserState;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class CancelBetCommand implements Command {
    private final ApplicationEventPublisher eventPublisher;
    private final LocalizationService localizationService;
    private final KeyboardService keyboardService;

    private final UserSessionService userSessionService;

    public CancelBetCommand(ApplicationEventPublisher eventPublisher,
                            LocalizationService localizationService,
                            KeyboardService keyboardService,
                            UserSessionService userSessionService) {
        this.eventPublisher = eventPublisher;
        this.localizationService = localizationService;
        this.keyboardService = keyboardService;
        this.userSessionService = userSessionService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }

        String message = update.getMessage().getText();
        Long chatId = update.getMessage().getChatId();

        String localizedMessage = localizationService.getLocalizedMessage(
                chatId,
                "bet.cancel"
        );

        return message.equals(localizedMessage) || message.equalsIgnoreCase("/betcancel");
    }

    @Override
    public void handle(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            long chatId = update.getMessage().getChatId();

            String profileText = localizationService.getLocalizedMessage(chatId, "bet.message.cancel");
            userSessionService.setUserState(chatId,UserState.IDLE);

            SendMessage message = SendMessage
                    .builder()
                    .chatId(chatId)
                    .text(profileText)
                    .replyMarkup(keyboardService.mainMenu(chatId))
                    .parseMode("HTML")
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, message));

        }
    }

    @Override
    public String getCommand() {
        return CommandName.CLOSE.getName();
    }


}
