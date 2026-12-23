package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.events.MessageEvent;
import com.betbot.events.MessageTrackerService;
import com.betbot.model.Event;
import com.betbot.model.enums.Category;
import com.betbot.services.BetSessionService;
import com.betbot.services.EventSessionService;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategorySelectCallback implements Command {
    private final ApplicationEventPublisher eventPublisher;
    private final EventSessionService eventSessionService;
    private final KeyboardService keyboardService;
    private final LocalizationService localizationService;
    private final BetSessionService betSessionService;
    private final MessageTrackerService messageTrackerService;

    public CategorySelectCallback(ApplicationEventPublisher eventPublisher, EventSessionService eventSessionService, KeyboardService keyboardService, LocalizationService localizationService, BetSessionService betSessionService, MessageTrackerService messageTrackerService) {
        this.eventPublisher = eventPublisher;
        this.eventSessionService = eventSessionService;
        this.keyboardService = keyboardService;
        this.localizationService = localizationService;
        this.betSessionService = betSessionService;
        this.messageTrackerService = messageTrackerService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) return false;
        return update.getCallbackQuery().getData().startsWith("category.button.");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        Integer messageId = update.getCallbackQuery().getMessage().getMessageId();
        String getData = update.getCallbackQuery().getData();

        String categoryName = getData.replace("category.button.", "" ).toUpperCase();
        Category selectedCategory = Category.valueOf(categoryName);  // как тут !!! все predictional получить

        List<Event> events = eventSessionService.getByCategory(selectedCategory);
        List<InlineKeyboardRow> eventsSelects = new ArrayList<>();

        for(Event event : events){
            // Используем ID матча (UUID). Он всегда короткий и уникальный.
            String key = "category.match." + event.getId();
            eventsSelects.add(new InlineKeyboardRow(
                    keyboardService.createInlineButtonNotLocalazed(chatId, event.getTitle(), key)
            ));


        }
        eventsSelects.add(new InlineKeyboardRow(
                keyboardService.createInlineButton(chatId, "button.back", "menu.bet.create")
        ));
        this.betSessionService.setCategory(chatId, selectedCategory);

        Integer lastMessageId = messageTrackerService.getLastMessageId(chatId);

        EditMessageText sendMessage =  EditMessageText.builder()
                .chatId(chatId)
                .messageId(lastMessageId)
                .text("Выберите ставку "  + selectedCategory.getDescription())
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
