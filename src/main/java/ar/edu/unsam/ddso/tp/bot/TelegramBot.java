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

@Component
@ConditionalOnProperty(name = "telegram.bot.token")
public class TelegramBot {

    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);
    private static final int MAX_CARACTERES = 4000;

    private final RestClient telegram;
    private final BotCommandHandler handler;
    private long offset = 0;
    private volatile boolean activo = true;

    public TelegramBot(@Value("${telegram.bot.token}") String token, BotCommandHandler handler) {
        this.telegram = RestClient.create("https://api.telegram.org/bot" + token);
        this.handler = handler;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void iniciar() {
        Thread hilo = new Thread(this::escuchar, "telegram-bot");
        hilo.setDaemon(true);
        hilo.start();
        log.info("Bot de Telegram escuchando mensajes");
    }

    @PreDestroy
    public void detener() {
        activo = false;
    }

    private void escuchar() {
        while (activo) {
            try {
                Map<String, Object> respuesta =
                        telegram.get()
                                .uri("/getUpdates?timeout=30&offset={offset}", offset)
                                .retrieve()
                                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
                procesar(respuesta);
            } catch (Exception e) {
                log.warn("Error al consultar Telegram: {}", e.getMessage());
                esperar();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void procesar(Map<String, Object> respuesta) {
        if (respuesta == null || respuesta.get("result") == null) {
            return;
        }
        for (Map<String, Object> update : (List<Map<String, Object>>) respuesta.get("result")) {
            offset = ((Number) update.get("update_id")).longValue() + 1;
            Map<String, Object> mensaje = (Map<String, Object>) update.get("message");
            if (mensaje == null || mensaje.get("text") == null) {
                continue;
            }
            long chatId = ((Number) ((Map<String, Object>) mensaje.get("chat")).get("id")).longValue();
            enviar(chatId, responder((String) mensaje.get("text")));
        }
    }

    private String responder(String texto) {
        try {
            return handler.responder(texto);
        } catch (Exception e) {
            log.error("Error al responder", e);
            return "Ocurrio un error al procesar tu consulta.";
        }
    }

    private void enviar(long chatId, String texto) {
        String recortado = texto.length() > MAX_CARACTERES ? texto.substring(0, MAX_CARACTERES) : texto;
        telegram.post()
                .uri("/sendMessage")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("chat_id", chatId, "text", recortado))
                .retrieve()
                .toBodilessEntity();
    }

    private void esperar() {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            activo = false;
        }
    }
}