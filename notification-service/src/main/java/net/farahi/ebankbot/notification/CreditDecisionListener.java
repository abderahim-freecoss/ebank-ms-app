package net.farahi.ebankbot.notification;

import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class CreditDecisionListener {
    private final NotificationService notifications;
    private final ObjectMapper json;

    public CreditDecisionListener(NotificationService notifications, ObjectMapper json) {
        this.notifications = notifications;
        this.json = json;
    }

    @KafkaListener(topics = "ebank.credit.events", groupId = "ebank-notifications")
    public void consume(String payload) {
        Decision decision = json.readValue(payload, Decision.class);
        if ("DECIDED".equals(decision.type())) {
            notifications.decision(decision.id(), decision.subject(), decision.reference(), decision.status());
        }
    }

    public record Decision(UUID id, String type, String reference, String subject, String status, String channel) {}
}
