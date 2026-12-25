package com.betbot.telegramm.bot.commands.impl.callback.menu;

import com.betbot.services.KeyboardService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

@Component
public class BackToMenuCallback extends AbstractBackMenu {


    public BackToMenuCallback(ApplicationEventPublisher eventPublisher,
                                 KeyboardService keyboardService
                                ) {
        super(eventPublisher, keyboardService);
    }

    @Override
    public String getCommand() {
        return "menu.back";
    }

    @Override
    protected InlineKeyboardMarkup buildKeyboard(Long chatId, Update update) {
        return getKeyboardService().mainMenu(chatId);
    }
}
