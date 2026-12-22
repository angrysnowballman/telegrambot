package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.telegramm.bot.commands.Command;
import com.betbot.telegramm.bot.util.language.LocalizationService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class BetCancelCallback implements Command {

    private final LocalizationService localizationService;

    public BetCancelCallback(LocalizationService localizationService) {
        this.localizationService = localizationService;
    }

    @Override
    public boolean canHandle(Update update) {
        return update.hasCallbackQuery() && update.getCallbackQuery().getData().equals("bet.cancel");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        Integer messageId = update.getCallbackQuery().getMessage().getMessageId();
//
//        if(update.contain)

        String text = localizationService.getLocalizedMessage(chatId, "bet.cancel");
    }

    @Override
    public String getCommand() {
        return "bet.cancel";
    }
}
