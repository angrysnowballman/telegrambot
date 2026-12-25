package com.betbot.telegramm.bot.commands.impl.callback.bet.back;

import com.betbot.services.KeyboardService;
import com.betbot.telegramm.bot.commands.impl.callback.menu.AbstractBackMenu;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

@Component
public class BackCategorySelectCallBack extends AbstractBackMenu {

    public BackCategorySelectCallBack(ApplicationEventPublisher eventPublisher, KeyboardService keyboardService) {
        super(eventPublisher, keyboardService);
    }

    @Override
    public String getCommand() {
        return "category.back";
    }

    @Override
    protected InlineKeyboardMarkup buildKeyboard(Long chatId, Update update) {
        return getKeyboardService().categoryMenu(chatId);
    }
}
