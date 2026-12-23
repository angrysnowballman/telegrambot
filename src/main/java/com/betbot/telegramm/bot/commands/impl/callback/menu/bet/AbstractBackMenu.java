package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.events.MessageEvent;
import com.betbot.services.KeyboardService;
import com.betbot.telegramm.bot.commands.Command;
import lombok.Getter;
import org.springframework.context.ApplicationEventPublisher;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;


public abstract class AbstractBackMenu implements Command {

    private final ApplicationEventPublisher eventPublisher;
    @Getter
    private final KeyboardService keyboardService;

    public AbstractBackMenu(ApplicationEventPublisher eventPublisher, KeyboardService keyboardService) {
        this.eventPublisher = eventPublisher;
        this.keyboardService = keyboardService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) return false;
        return update.getCallbackQuery().getData().startsWith(getCommand());
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        Integer messageId = update.getCallbackQuery().getMessage().getMessageId();

        EditMessageReplyMarkup edit = EditMessageReplyMarkup.builder()
                .chatId(chatId)
                .messageId(messageId)
                .replyMarkup(buildKeyboard(chatId, update))
                .build();

        eventPublisher.publishEvent(new MessageEvent(this, edit));
    }

    @Override
    public abstract String getCommand();

    /**
     * Подкласс решает, какую клавиатуру показать.
     */
    /**
     *
     * @param chatId - id пользователя telegram
     * @param update
     * @return
     */
    protected abstract InlineKeyboardMarkup buildKeyboard(Long chatId, Update update);


}
