package com.betbot.telegramm.bot.util.language;

import com.betbot.services.UserSessionService;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class LocalizationService {

    private final UserSessionService userSessionService;
    private final MessageSource messageSource;

    public LocalizationService(UserSessionService userSessionService, MessageSource messageSource) {
        this.userSessionService = userSessionService;
        this.messageSource = messageSource;
    }

    public String getMessage(Long chatId, String key, Object... args) {
        return getLocalizedMessage(chatId, key, args);
    }
    //удалить с 20-24
    public String getLocalizedMessage(Long chatId, String key, Object... arg){
        Locale locale = userSessionService.getLocale(chatId);

        return messageSource.getMessage(key, arg, locale);
    }


    public String getLocalizedMessage(Locale locale, String key, Object... arg){
        return messageSource.getMessage(key, arg, locale);
    }


    public String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public String getLocalizedMessageSafe(Long chatId, String key, Object... args) {
        try {
            return getLocalizedMessage(chatId, key, args);
        } catch (NoSuchMessageException e) {
            return key;
        }
    }

    public String joinMessages(Long chatId, String delimiter, String... keys) {
        List<String> messages = new ArrayList<>();
        for (String key : keys) {
            messages.add(getLocalizedMessage(chatId, key));
        }
        return String.join(delimiter, messages);
    }


}
