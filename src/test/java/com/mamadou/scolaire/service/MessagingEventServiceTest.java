package com.mamadou.scolaire.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

class MessagingEventServiceTest {

    private final MessagingEventService service = new MessagingEventService();

    @Test
    void devraitAccepterAbonnementEtDiffusion() {
        SseEmitter emitter = service.subscribe("admin");

        assertThat(emitter).isNotNull();
        assertThatCode(() -> {
            service.publish("admin", MessagingEventService.MESSAGE, Map.of("conversationId", 1L));
            service.publish(List.of("admin", "professeur"), MessagingEventService.CONVERSATION, Map.of("conversationId", 1L));
            service.publish("inconnu", MessagingEventService.CONTACTS, Map.of("login", "admin"));
            service.heartbeat();
        }).doesNotThrowAnyException();

        emitter.complete();
    }
}
