package com.betbot.telegramm.bot.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "telegram.bot")
public class AdminProperties {

    private List<Long> admins = new ArrayList<>();
}
