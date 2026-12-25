package com.betbot.telegramm.bot.commands.impl.callback.bet.ending;

import com.betbot.events.MessageEvent;
import com.betbot.events.MessageTrackerService;
import com.betbot.events.UpdateEvent;
import com.betbot.model.Bet;
import com.betbot.model.Event;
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


@Service
public class SummaryCallback implements Command {
    private final KeyboardService keyboardService;
    private final ApplicationEventPublisher eventPublisher;
    private final BetSessionService betSessionService;
    private final LocalizationService localizationService;
    private final UserSessionService userSessionService;
    private final EventSessionService eventSessionService;
    private final MessageTrackerService messageTrackerService;


    public SummaryCallback(KeyboardService keyboardService, ApplicationEventPublisher eventPublisher, BetSessionService betSessionService, LocalizationService localizationService, UserSessionService userSessionService, EventSessionService eventSessionService, MessageTrackerService messageTrackerService) {
        this.keyboardService = keyboardService;
        this.eventPublisher = eventPublisher;
        this.betSessionService = betSessionService;
        this.localizationService = localizationService;
        this.userSessionService = userSessionService;
        this.eventSessionService = eventSessionService;
        this.messageTrackerService = messageTrackerService;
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

        if (data.equals("/start")) {
            userSessionService.setUserState(chatId, UserState.IDLE);
            eventPublisher.publishEvent(new UpdateEvent(this, update));
            return;
        }


        int amount = Integer.parseInt(data);
        Bet bet = betSessionService.setAmount(chatId, amount);
        Event event = eventSessionService.getById(bet.getEventId());
        String title = event.getTitle() != null ? event.getTitle() : "матч";
        String[] teams = title.split("\\s*[-–—]\\s*", 2);
        String homeTeam = teams.length > 0 ? teams[0].trim() : "";
        String awayTeam = teams.length > 1 ? teams[1].trim() : "";

        String category = localizationService.getLocalizedMessage(chatId, event.getCategory().getTextKey());

        // Локализация прогноза (с подстановкой команд)
        String prediction = localizationService.getLocalizedMessage(
                chatId,
                "category.select." + bet.getPrediction().name()
        ).formatted(homeTeam, awayTeam);
        String text = String.format(
                localizationService.getLocalizedMessage(chatId, "amount.input.select"),
                category,      // 🏆 Спорт
                title,         // 🏟 Матч
                prediction,    // 🎯 Прогноз
                amount         // 💵 Сумма ставки
        );

        Integer lastMessageId = messageTrackerService.getLastMessageId(chatId);

        EditMessageText message = EditMessageText.builder()
                .chatId(chatId)
                .messageId(lastMessageId)
                .text(text)
                .replyMarkup(keyboardService.amountAcceptBet(chatId))
                .parseMode("HTML")
                .build();

        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    @Override
    public String getCommand() {
        return "";
    }
}
