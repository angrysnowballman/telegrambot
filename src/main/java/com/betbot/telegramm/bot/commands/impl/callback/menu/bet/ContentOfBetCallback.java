package com.betbot.telegramm.bot.commands.impl.callback.menu.bet;

import com.betbot.events.MessageEvent;
import com.betbot.model.Bet;
import com.betbot.model.Event;
import com.betbot.model.enums.Prediction;
import com.betbot.services.BetSessionService;
import com.betbot.services.EventSessionService;
import com.betbot.services.KeyboardService;
import com.betbot.telegramm.bot.commands.Command;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Locale;
import java.util.UUID;

@Component
public class ContentOfBetCallback implements Command {
    private final EventSessionService eventSessionService;
    private final KeyboardService keyboardService;
    private final ApplicationEventPublisher eventPublisher;
    private final BetSessionService betSessionService;

    public ContentOfBetCallback(EventSessionService eventSessionService, KeyboardService keyboardService, ApplicationEventPublisher eventPublisher, BetSessionService betSessionService) {
        this.eventSessionService = eventSessionService;
        this.keyboardService = keyboardService;
        this.eventPublisher = eventPublisher;
        this.betSessionService = betSessionService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) return false;
        return update.getCallbackQuery().getData().startsWith("category.select");
    }

    @Override
    public void handle(Update update) {

        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        String getData = update.getCallbackQuery().getData();
        try {

            String[] arrPredicts = getData.split("\\.");

            String predName = arrPredicts[arrPredicts.length - 1];

            Prediction prediction = Prediction.valueOf(predName);

            Bet bet = this.betSessionService.setPrediction(chatId, prediction);


            Event event = this.eventSessionService.getById(bet.getIdBet());

            String title = event.getTitle() != null ? event.getTitle() : "матч";
            String[] teams = title.split("\\s*[-–—]\\s*", 2);
            String homeTeam = teams.length > 0 ? teams[0].trim() : null;
            String awayTeam = teams.length > 1 ? teams[1].trim() : null;

            String predictionIcon = switch (prediction) {
                case HW -> "🏠" + " " + prediction.getDescription() + ": " + homeTeam;
                case AW -> "✈️" + " " + prediction.getDescription() + ": " + awayTeam;
                case DW -> "🤝" + " " + prediction.getDescription();
                default -> "🎯";

            };

            // ---- разбираем команды из заголовка матча ----



            String coefficient = event.getCoefficient() > 0
                    ? "%.2f".formatted(event.getCoefficient())
                    : "—";
            String category = event.getCategory() != null
//   !!!            ? event.getCategory().name()
                    ? event.getCategory().getDescription()
                    : "—";

            // ---- собираем красивое сообщение ----
            String text = """
                    📋 <b>Карточка матча</b>
                    ━━━━━━━━━━━━━━━━━
                    🏟 <b>%s</b>
                    📂 Категория: %s
                    💰 Коэффициент: <b>%s</b>
                    
                    🎯 Ваш прогноз: %s
                    
                    💵 Теперь введите сумму ставки:
                    """.formatted(title, category, coefficient, predictionIcon);

            SendMessage sendMessage = SendMessage.builder()
                    .chatId(chatId)
                    .text(text)
                    .parseMode("HTML")
                    .build();


            eventPublisher.publishEvent(new MessageEvent(this, sendMessage));

        } catch (IllegalArgumentException e) {
            // Если в callbackData пришел мусор (например, "category.select.UNKNOWN")
            SendMessage errorMsg = SendMessage.builder()
                    .chatId(chatId)
                    .text("Ошибка: неизвестный исход.")
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, errorMsg));
        }

    }

    @Override
    public String getCommand() {
        return "category.select";
    }
}
