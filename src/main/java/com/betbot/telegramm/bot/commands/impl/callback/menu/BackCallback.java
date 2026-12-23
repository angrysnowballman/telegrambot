//package com.betbot.telegramm.bot.commands.impl.callback.menu;
//
//import com.betbot.events.MessageEvent;
//import com.betbot.events.MessageTrackerService;
//import com.betbot.model.Bet;
//import com.betbot.model.Event;
//import com.betbot.model.enums.Category;
//import com.betbot.services.BetSessionService;
//import com.betbot.services.EventSessionService;
//import com.betbot.services.KeyboardService;
//import com.betbot.services.UserSessionService;
//import com.betbot.telegramm.bot.commands.Command;
//import com.betbot.telegramm.bot.util.language.LocalizationService;
//import org.springframework.context.ApplicationEventPublisher;
//import org.springframework.stereotype.Component;
//import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
//import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
//import org.telegram.telegrambots.meta.api.objects.Update;
//import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
//import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@Component
//public class BackCallback implements Command {
//    private final ApplicationEventPublisher eventPublisher;
//    private final EventSessionService eventSessionService;
//    private final KeyboardService keyboardService;
//    private final BetSessionService betSessionService;
//    private final MessageTrackerService messageTrackerService;
//    private final LocalizationService localizationService;
//
//    public BackCallback(ApplicationEventPublisher eventPublisher,
//                        EventSessionService eventSessionService,
//                        KeyboardService keyboardService,
//                        BetSessionService betSessionService,
//                        MessageTrackerService messageTrackerService, LocalizationService localizationService) {
//        this.eventPublisher = eventPublisher;
//        this.eventSessionService = eventSessionService;
//        this.keyboardService = keyboardService;
//        this.betSessionService = betSessionService;
//        this.messageTrackerService = messageTrackerService;
//        this.localizationService = localizationService;
//    }
//
//    @Override
//    public boolean canHandle(Update update) {
//        if (!update.hasCallbackQuery()) return false;
//        String data = update.getCallbackQuery().getData();
//        return data.equals("menu.main") || data.startsWith("category.back");
//    }
//
//    @Override
//    public void handle(Update update) {
//        Long chatId = update.getCallbackQuery().getMessage().getChatId();
//        String data = update.getCallbackQuery().getData();
//        Integer lastMessageId = messageTrackerService.getLastMessageId(chatId);
//
//        if ("menu.main".equals(data)) {
//            String text = localizationService.getLocalizedMessage(chatId, "menu.message.start");
//            EditMessageText edit = EditMessageText.builder()
//                    .chatId(chatId)
//                    .messageId(lastMessageId)
//                    .text(text)
//                    .replyMarkup(keyboardService.mainMenu(chatId))
//                    .parseMode("HTML")
//                    .build();
//            eventPublisher.publishEvent(new MessageEvent(this, edit));
//            return;
//        }
//
//        Category category = betSessionService.getByChatId(chatId).getCategory();
//        List<Event> events = eventSessionService.getByCategory(category);
//        List<InlineKeyboardRow> eventsSelects = new ArrayList<>();
//        for (Event event : events) {
//            String key = "category.match." + event.getId();
//            eventsSelects.add(new InlineKeyboardRow(
//                    keyboardService.createInlineButtonNotLocalazed(chatId, event.getTitle(), key)
//            ));
//        }
//        eventsSelects.add(new InlineKeyboardRow(
//                keyboardService.createInlineButton(chatId, "button.back", "menu.bet.create")
//        ));
//
//        EditMessageText edit = EditMessageText.builder()
//                .chatId(chatId)
//                .messageId(lastMessageId)
//                .text("Выберите ставку " + category.getDescription())
//                .replyMarkup(new InlineKeyboardMarkup(eventsSelects))
//                .parseMode("HTML")
//                .build();
//        eventPublisher.publishEvent(new MessageEvent(this, edit));
//    }
//
//    @Override
//    public String getCommand() {
//        return "category.back";
//    }
//}