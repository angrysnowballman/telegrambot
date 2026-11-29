//package com.betbot.telegramm.bot.commands.impl.callback.bet;
//
//import com.betbot.events.MessageEvent;
//import com.betbot.model.enums.TypeOfBet;
//import com.betbot.services.KeyboardService;
//import com.betbot.services.UserSessionService;
//import com.betbot.telegramm.bot.commands.Command;
//import com.betbot.telegramm.bot.commands.enums.CommandName;
//import com.betbot.telegramm.bot.util.language.LocalizationService;
//import org.springframework.context.ApplicationEventPublisher;
//import org.springframework.stereotype.Component;
//import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
//import org.telegram.telegrambots.meta.api.objects.Update;
//
//@Component
//public class MakeNewBetCollback implements Command {
//    private final ApplicationEventPublisher eventPublisher;
//    private final LocalizationService localizationService;
//    private final KeyboardService keyboardService;
//    private final UserSessionService userSessionService;
//
//
//    public MakeNewBetCollback(ApplicationEventPublisher eventPublisher, LocalizationService localizationService, KeyboardService keyboardService, UserSessionService userSessionService) {
//        this.eventPublisher = eventPublisher;
//        this.localizationService = localizationService;
//        this.keyboardService = keyboardService;
//        this.userSessionService = userSessionService;
//    }
//
//    @Override
//    public boolean canHandle(Update update) {
//        if(!update.hasCallbackQuery()) return false;
//
//        String callbackData = update.getCallbackQuery().getData();
//        return "button.bet.create".equals(callbackData);
//    }
//
//    @Override
//    public void handle(Update update) {
//        if(update.hasMessage() && update.getMessage().hasText()) {
//            long chatId = update.getMessage().getChatId();
//            int balance = userSessionService.getBalance(chatId);
//
//            String betCreateMessage = localizationService.getLocalizedMessage(chatId, "bet.message.create");;
//            if (balance < 100) {
//                SendMessage errorMsg = SendMessage.builder()
//                        .chatId(chatId)
//                        .text(betCreateMessage)
//                        .build();
//                eventPublisher.publishEvent(new MessageEvent(this, errorMsg));
//            } else if(balance > 100) {
//                SendMessage message = SendMessage.builder()
//                        .chatId(chatId)
//                        .text("bet " + typeOfBet.getDescription())
//                        .build();
//                eventPublisher.publishEvent(new MessageEvent(this, message));
//            }
//
//        }
//    }
//
//    @Override
//    public String getCommand() {
//        return CommandName.NEW_BET.getName();
//    }
//}
