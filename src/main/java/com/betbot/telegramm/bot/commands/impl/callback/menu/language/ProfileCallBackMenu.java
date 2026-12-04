package com.betbot.telegramm.bot.commands.impl.callback.menu.language;

import com.betbot.events.MessageEvent;
import com.betbot.model.Bet;
import com.betbot.services.BetSessionService;
import com.betbot.services.UserSessionService;
import com.betbot.telegramm.bot.commands.Command;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.List;

@Component
public class ProfileCallBackMenu implements Command {
    private final ApplicationEventPublisher eventPublisher;
    private final UserSessionService userSessionService;
    private final BetSessionService betSessionService;


    public ProfileCallBackMenu(ApplicationEventPublisher eventPublisher, UserSessionService userSessionService, BetSessionService betSessionService) {
        this.betSessionService = betSessionService;
        this.eventPublisher = eventPublisher;
        this.userSessionService = userSessionService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) return false;
        return update.getCallbackQuery().getData().equals("menu.profile");
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        List<Bet> bets = betSessionService.getAll(chatId);
        StringBuilder text = new StringBuilder("<b>🎫 Ваши ставки:</b>\n\n");

        if (bets.isEmpty()) {
            text.append("У Вас нет ставок");
        } else {
            for (Bet b : bets) {
                text.append("Матч: ").append(b.getCategory()).append("\n")
                        .append("Исход: ").append(b.getPrediction().getDescription()).append("\n")
                        .append("Сумма: ").append(b.getAmount()).append(" ₽\n")
                        .append("Статус: ").append(b.isWin()).append("\n\n");
            }
        }

        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text.toString())
                .parseMode("HTML")
                .build();

        eventPublisher.publishEvent(new MessageEvent(this, message));

    }

    @Override
    public String getCommand() {
        return "menu.mybets";
    }
}
