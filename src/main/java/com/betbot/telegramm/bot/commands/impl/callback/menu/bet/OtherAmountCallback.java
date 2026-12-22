package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.events.MessageEvent;
import com.betbot.events.MessageTrackerService;
import com.betbot.services.BetSessionService;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.model.UserState;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class OtherAmountCallback implements Command {
    private final KeyboardService keyboardService;
    private final ApplicationEventPublisher eventPublisher;
    private final BetSessionService betSessionService;
    private final LocalizationService localizationService;
    private final UserSessionService userSessionService;
    private final MessageTrackerService messageTrackerService;

    public OtherAmountCallback(KeyboardService keyboardService, ApplicationEventPublisher eventPublisher, BetSessionService betSessionService, LocalizationService localizationService, UserSessionService userSessionService, MessageTrackerService messageTrackerService) {
        this.keyboardService = keyboardService;
        this.eventPublisher = eventPublisher;
        this.betSessionService = betSessionService;
        this.localizationService = localizationService;
        this.userSessionService = userSessionService;
        this.messageTrackerService = messageTrackerService;
    }


    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }

        Long chatId = update.getMessage().getChatId();
        UserState state = userSessionService.getState(chatId);


        return state!= null && state.equals(UserState.WAITING_OTHER_PRICE);
    }

    @Override
    public void handle(Update update) {
        long chatId = update.getMessage().getChatId();
        Integer messageId = update.getMessage().getMessageId();
        String text = update.getMessage().getText().trim();

        if(text.equals("/start")){
            userSessionService.setUserState(chatId, UserState.IDLE);
            return;
        }

        Integer lastMessageId = messageTrackerService.getLastMessageId(chatId);


        try {
            int amount = Integer.parseInt(text);
            if(amount < 100){
                throw new NumberFormatException("Сумма должна быть минимум 100р");
            }
            betSessionService.setAmount(chatId, amount);

            processCustomAmount(chatId, amount);
        }catch (NumberFormatException e){
            String error = localizationService.getLocalizedMessage(chatId, "error.validate.amount");

            EditMessageText sendMessage =  EditMessageText.builder()
                    .chatId(chatId)
                    .messageId(lastMessageId)
                    .text(error)
                    .parseMode("HTML")
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, sendMessage));
        }
    }

    private void processCustomAmount(Long chatId, int lastMessageId){
        userSessionService.setUserState(chatId, UserState.IDLE);
        String success = localizationService.getLocalizedMessage(chatId, "amount.select.method");

        EditMessageText sendMessage =  EditMessageText.builder()
                .chatId(chatId)
                .messageId(lastMessageId)
                .text(success)
                .parseMode("HTML")
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, sendMessage));
    }

    @Override
    public String getCommand() {
        return "";
    }
}
