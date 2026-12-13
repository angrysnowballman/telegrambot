package com.betbot.telegramm.bot.commands.impl.callback.menu.payment;

import com.betbot.events.MessageEvent;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.commands.enums.CommandName;
import com.betbot.telegramm.bot.model.UserState;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import com.betbot.services.PaymentSessionService;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class PriceCallback implements Command {
    private final LocalizationService localizationService;

    private final KeyboardService keyboardService;

    private final ApplicationEventPublisher eventPublisher;
    private final UserSessionService userSessionService;
    private final PaymentSessionService paymentSessionService;

    public PriceCallback(LocalizationService localizationService, KeyboardService keyboardService, ApplicationEventPublisher eventPublisher, UserSessionService userSessionService, PaymentSessionService paymentSessionService) {
        this.localizationService = localizationService;
        this.keyboardService = keyboardService;
        this.eventPublisher = eventPublisher;
        this.userSessionService = userSessionService;
        this.paymentSessionService = paymentSessionService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) {
            return false;
        }
        String data = update.getCallbackQuery().getData();
        return data.startsWith("payment.amount");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        Integer messageId = update.getCallbackQuery().getMessage().getMessageId();
        String data = update.getCallbackQuery().getData();

        if ("payment.amount.other".equals(data)) {
            handleOtherPrice(chatId, messageId);
        } else {
            int price = Integer.parseInt(data.substring(15)); // "payment.amount." = 15 chars
            paymentSessionService.setAmountRub(chatId, price);
            handlePriceSelection(chatId, messageId, price);
        }
    }

    private void handlePriceSelection(Long chatId, Integer messageId, int price) {
        String languagePrompt = String.format(
                localizationService.getLocalizedMessage(chatId, "payment.amount.select_method"),
                price
        );

        EditMessageText editMessage = EditMessageText.builder()
                .chatId(chatId.toString())
                .messageId(messageId)
                .text(languagePrompt)
                .replyMarkup(keyboardService.backBalanceOfPayMenu(chatId))
                .parseMode("HTML")
                .build();

        eventPublisher.publishEvent(new MessageEvent(this, editMessage));
    }

    private void handleOtherPrice(Long chatId, Integer messageId) {
        String prompt = localizationService.getLocalizedMessage(chatId, "payment.amount.enter_custom");

        EditMessageText message = EditMessageText.builder()
                .chatId(chatId.toString())
                .messageId(messageId)
                .text(prompt)
                .replyMarkup(keyboardService.backBalanceMenu(chatId))
                .parseMode("HTML")
                .build();

        userSessionService.setUserState(chatId, UserState.WAITING_OTHER_PRICE);

        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    @Override
    public String getCommand() {
        return  "PRICE";
    }
}
