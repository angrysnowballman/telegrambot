package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.events.MessageEvent;
import com.betbot.events.MessageTrackerService;
import com.betbot.model.Bet;
import com.betbot.model.Event;
import com.betbot.model.enums.Prediction;
import com.betbot.services.BetSessionService;
import com.betbot.services.EventSessionService;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.model.UserState;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Locale;
import java.util.UUID;

@Component
public class ContentOfBetCallback implements Command {
    private final EventSessionService eventSessionService;
    private final KeyboardService keyboardService;
    private final ApplicationEventPublisher eventPublisher;
    private final BetSessionService betSessionService;
    private final LocalizationService localizationService;
    private final UserSessionService userSessionService;
    private final MessageTrackerService messageTrackerService;

    public ContentOfBetCallback(EventSessionService eventSessionService, KeyboardService keyboardService, ApplicationEventPublisher eventPublisher, BetSessionService betSessionService, LocalizationService localizationService, UserSessionService userSessionService, MessageTrackerService messageTrackerService) {
        this.eventSessionService = eventSessionService;
        this.keyboardService = keyboardService;
        this.eventPublisher = eventPublisher;
        this.betSessionService = betSessionService;
        this.localizationService = localizationService;
        this.userSessionService = userSessionService;
        this.messageTrackerService = messageTrackerService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) return false;
        return update.getCallbackQuery().getData().startsWith("category.select");
    }

    @Override
    public void handle(Update update) {

        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        Integer messageId = update.getCallbackQuery().getMessage().getMessageId();
        String getData = update.getCallbackQuery().getData();
        try {

            String[] arrPredicts = getData.split("\\.");

            String predName = arrPredicts[arrPredicts.length - 1];

            Prediction prediction = Prediction.valueOf(predName);

            Bet bet = this.betSessionService.setPrediction(chatId, prediction);

            Event event = this.eventSessionService.getById(bet.getIdBet());



            String title = event.getTitle() != null ? event.getTitle() : "матч";
            String[] teams = title.split("\\s*[-–—]\\s*", 2);
            String homeTeam = teams.length > 0 ? teams[0].trim() : null;
            String awayTeam = teams.length > 1 ? teams[1].trim() : null;

            String predictionIcon = localizationService.getLocalizedMessage(chatId, getData)
                    .formatted(homeTeam, awayTeam);

            String coefficient = "%.2f".formatted(event.getCoefficient());

            String category = event.getCategory().getDescription();

            // TODO: перенести в нейронку
            String text = localizationService.getLocalizedMessage(
                    chatId,
                    "bet.card.text",
                    title, category, coefficient, predictionIcon
            );

            userSessionService.setUserState(chatId, UserState.WAITING_BET_PRICE);

            Integer lastMessageId = messageTrackerService.getLastMessageId(chatId);

            EditMessageText sendMessage =  EditMessageText.builder()
                    .chatId(chatId)
                    .messageId(lastMessageId)
                    .text(text)
                    .parseMode("HTML")
                    .build();

            eventPublisher.publishEvent(new MessageEvent(this, sendMessage));


        } catch (IllegalArgumentException e) {
            SendMessage errorMsg = SendMessage.builder()
                    .chatId(chatId)
                    .text("Ошибка: неизвестный исход.")
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, errorMsg));
        }

    }

    @Override
    public String getCommand() {
        return "category.select";
    }
}
