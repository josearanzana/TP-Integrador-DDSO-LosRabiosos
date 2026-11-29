package ar.edu.unsam.ddso.tp.bot;

import jakarta.annotation.PreDestroy;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Telegram client using long polling (no public url needed). It only starts when the
 * TELEGRAM_BOT_TOKEN environment variable (property telegram.bot.token) is set.
 */
@Component
@ConditionalOnProperty(name = "telegram.bot.token")
public class TelegramBot {

    private static final Logger LOG = LoggerFactory.getLogger(TelegramBot.class);
    private static final int MAX_MESSAGE_LENGTH = 4000;
    private static final long RETRY_DELAY_MS = 5000;

    private final RestClient telegram;
    private final BotCommandHandler handler;
    private long offset;
    private volatile boolean running = true;

    public TelegramBot(@Value("${telegram.bot.token}") String token, BotCommandHandler handler) {
        this.telegram = RestClient.create("https://api.telegram.org/bot" + token);
        this.handler = handler;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        Thread thread = new Thread(this::listen, "telegram-bot");
        thread.setDaemon(true);
        thread.start();
        LOG.info("Telegram bot listening for messages");
    }

    @PreDestroy
    public void stop() {
        running = false;
    }

    private void listen() {
        while (running) {
            try {
                Map<String, Object> response =
                        telegram.get()
                                .uri("/getUpdates?timeout=30&offset={offset}", offset)
                                .retrieve()
                                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
                process(response);
            } catch (Exception e) {
                LOG.warn("Error polling Telegram: {}", e.getMessage());
                waitBeforeRetry();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void process(Map<String, Object> response) {
        if (response == null || response.get("result") == null) {
            return;
        }
        for (Map<String, Object> update : (List<Map<String, Object>>) response.get("result")) {
            offset = ((Number) update.get("update_id")).longValue() + 1;
            Map<String, Object> message = (Map<String, Object>) update.get("message");
            if (message == null || message.get("text") == null) {
                continue;
            }
            Map<String, Object> chat = (Map<String, Object>) message.get("chat");
            long chatId = ((Number) chat.get("id")).longValue();
            send(chatId, reply((String) message.get("text")));
        }
    }

    private String reply(String text) {
        try {
            return handler.reply(text);
        } catch (Exception e) {
            LOG.error("Error answering a bot message", e);
            return "Ocurrio un error al procesar tu consulta.";
        }
    }

    private void send(long chatId, String text) {
        String trimmed =
                text.length() > MAX_MESSAGE_LENGTH ? text.substring(0, MAX_MESSAGE_LENGTH) : text;
        telegram.post()
                .uri("/sendMessage")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("chat_id", chatId, "text", trimmed))
                .retrieve()
                .toBodilessEntity();
    }

    private void waitBeforeRetry() {
        try {
            Thread.sleep(RETRY_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            running = false;
        }
    }
}
