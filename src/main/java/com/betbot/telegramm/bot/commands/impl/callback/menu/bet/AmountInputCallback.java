package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.events.MessageEvent;
import com.betbot.services.BetSessionService;
import com.betbot.services.EventSessionService;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.model.UserState;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;


@Service
public class AmountInputCallback implements Command {
    private final KeyboardService keyboardService;
    private final ApplicationEventPublisher eventPublisher;
    private final BetSessionService betSessionService;
    private final LocalizationService localizationService;
    private final UserSessionService userSessionService;

    public AmountInputCallback( KeyboardService keyboardService, ApplicationEventPublisher eventPublisher, BetSessionService betSessionService, LocalizationService localizationService, UserSessionService userSessionService) {
        this.keyboardService = keyboardService;
        this.eventPublisher = eventPublisher;
        this.betSessionService = betSessionService;
        this.localizationService = localizationService;
        this.userSessionService = userSessionService;
    }


    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        Long chatId = update.getMessage().getChatId();

        UserState state = userSessionService.getState(chatId);

        return state != null && state.equals(UserState.WAITING_BET_PRICE);

    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getMessage().getChatId();
        String data = update.getMessage().getText();
        Integer messageId = update.getMessage().getMessageId();

        if(data.equals("/start")){
            userSessionService.setUserState(chatId, UserState.IDLE);
            return;
        }
//
//        if("amount.input.other".equals(data)){
//            handleOtherAmount(chatId, messageId);
//        }else{
            int amount = Integer.parseInt(data);
            betSessionService.setAmount(chatId, amount);
            handleAmountSelection(chatId, messageId, amount);
//        }
    }

    private void handleOtherAmount(Long chatid, Integer messageId){
        String text = localizationService.getLocalizedMessage(chatid, "amount.input.custom" );
        EditMessageText message =  EditMessageText.builder()
                .chatId(chatid)
                .messageId(messageId)
                .text(text)
                .replyMarkup(keyboardService.amountInputMenu(chatid))
                .parseMode("HTML")
                .build();

        userSessionService.setUserState(chatid, UserState.WAITING_OTHER_PRICE);
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    private void handleAmountSelection(Long chatid, Integer messageId, int amount){
        String text = localizationService.getLocalizedMessage(chatid, "amount.input.select" );
        EditMessageText message =  EditMessageText.builder()
                .chatId(chatid)
                .messageId(messageId)
                .text(text)
                .replyMarkup(keyboardService.amountInputMenu(chatid))
                .parseMode("HTML")
                .build();

        eventPublisher.publishEvent(new MessageEvent(this, message));
    }



    @Override
    public String getCommand() {
        return "";
    }
}
