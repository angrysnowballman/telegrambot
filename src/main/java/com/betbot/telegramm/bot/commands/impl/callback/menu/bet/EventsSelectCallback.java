package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.events.MessageEvent;
import com.betbot.events.MessageTrackerService;
import com.betbot.model.enums.Prediction;
import com.betbot.services.BetSessionService;
import com.betbot.services.EventSessionService;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.ArrayList;
import java.util.List;

@Component
public class EventsSelectCallback implements Command {
    private final EventSessionService eventSessionService;
    private final KeyboardService keyboardService;
    private final ApplicationEventPublisher eventPublisher;
    private final BetSessionService betSessionService;
    private final UserSessionService userSessionService;
    private final MessageTrackerService messageTrackerService;

    public EventsSelectCallback(EventSessionService eventSessionService, KeyboardService keyboardService, ApplicationEventPublisher eventPublisher, BetSessionService betSessionService, UserSessionService userSessionService, MessageTrackerService messageTrackerService) {
        this.eventSessionService = eventSessionService;
        this.keyboardService = keyboardService;
        this.eventPublisher = eventPublisher;
        this.betSessionService = betSessionService;
        this.userSessionService = userSessionService;
        this.messageTrackerService = messageTrackerService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) return false;
        return update.getCallbackQuery().getData().startsWith("category.match");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        String getData = update.getCallbackQuery().getData();

        String[] arrMatch = getData.split("\\.");
        String matchId = arrMatch[arrMatch.length - 1];
        betSessionService.setEventId(chatId, matchId);

        List<Prediction> predictions= List.of(Prediction.values());
        List<InlineKeyboardRow> eventsSelects = new ArrayList<>();
             for(Prediction predict : predictions){
            String key = "category.select." + predict.name();
            eventsSelects.add(new InlineKeyboardRow(
                    keyboardService.createInlineButtonNotLocalazed(chatId, predict.getDescription(), key)
            ));
        }

        Integer lastMessageId = messageTrackerService.getLastMessageId(chatId);

        EditMessageText sendMessage =  EditMessageText.builder()
                .chatId(chatId)
                .messageId(lastMessageId)
                .text("Выберите варинат исхода ")
                .replyMarkup( new InlineKeyboardMarkup(eventsSelects))
                .parseMode("HTML")
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, sendMessage));

    }

    @Override
    public String getCommand() {
        return "category.select";
    }
}
