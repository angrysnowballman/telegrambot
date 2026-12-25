package com.betbot.telegramm.bot.commands.impl.callback.bet.back;

import com.betbot.model.enums.Prediction;
import com.betbot.services.KeyboardService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.impl.callback.menu.AbstractBackMenu;
import com.betbot.telegramm.bot.model.UserState;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

import java.util.List;

@Component
public class BackContentOfBetCallBack extends AbstractBackMenu {

    private final UserSessionService userSessionService;

    public BackContentOfBetCallBack(ApplicationEventPublisher eventPublisher,
                                    KeyboardService keyboardService,
                                    UserSessionService userSessionService) {
        super(eventPublisher, keyboardService);
        this.userSessionService = userSessionService;
    }

    @Override
    public String getCommand() {
        return "bet.back.predict";
    }

    @Override
    protected InlineKeyboardMarkup buildKeyboard(Long chatId, Update update) {
        userSessionService.setUserState(chatId, UserState.IDLE); // поставь своё значение состояния выбора исхода
        return getKeyboardService().eventSelectMenu(chatId, List.of(Prediction.values()));
    }
}