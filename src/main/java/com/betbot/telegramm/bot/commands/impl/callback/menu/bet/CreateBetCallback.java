package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.events.MessageEvent;
import com.betbot.services.KeyboardService;
import com.betbot.telegramm.bot.commands.Command;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class CreateBetCallback implements Command {
    private final KeyboardService keyboardService;
    private final ApplicationEventPublisher eventPublisher;

    public CreateBetCallback(KeyboardService keyboardService, ApplicationEventPublisher applicationEventPublisher) {
        this.keyboardService = keyboardService;
        this.eventPublisher = applicationEventPublisher;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) return false;
        return update.getCallbackQuery().getData().equals("menu.bet.create");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();

        StringBuilder text = new StringBuilder("<b>Выберите вид спорта:</b>\n\n");

        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text.toString())
                .replyMarkup(keyboardService.categoryMenu(chatId))
                .parseMode("HTML")
                .build();



        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    @Override
    public String getCommand() {
        return "menu.bet.create";
    }


}
