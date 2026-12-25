package com.betbot.telegramm.bot.commands.impl.callback.bet.back;

import com.betbot.model.Event;
import com.betbot.services.BetSessionService;
import com.betbot.telegramm.bot.commands.impl.callback.menu.AbstractBackMenu;
import org.telegram.telegrambots.meta.api.objects.Update;
import com.betbot.services.EventSessionService;
import com.betbot.services.KeyboardService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.util.List;

@Component
public class BackToMatchesCallBack extends AbstractBackMenu {

    private final BetSessionService betSessionService;
    private final EventSessionService eventSessionService;

    public BackToMatchesCallBack(ApplicationEventPublisher eventPublisher,
                                 KeyboardService keyboardService,
                                 BetSessionService betSessionService,
                                 EventSessionService eventSessionService) {
        super(eventPublisher, keyboardService);
        this.betSessionService = betSessionService;
        this.eventSessionService = eventSessionService;
    }

    @Override
    public String getCommand() {
        return "match.back";
    }



    @Override
    protected InlineKeyboardMarkup buildKeyboard(Long chatId, Update update) {
        List<Event> events = eventSessionService.getByCategory(betSessionService.getCategory(chatId));
        return getKeyboardService().matchSelect(chatId, events);
    }
}
