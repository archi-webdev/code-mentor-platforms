package com.yourname.codementor.config;

import com.yourname.codementor.bot.CodeMentorBot;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Configuration
public class BotConfig {
    @Bean
    public TelegramBotsApi telegramBotsApi(CodeMentorBot codeMentorBot) {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(codeMentorBot);
            return botsApi;
        } catch (TelegramApiException e) {
            throw new RuntimeException("Failed to register bot ", e);
        }
    }
}
