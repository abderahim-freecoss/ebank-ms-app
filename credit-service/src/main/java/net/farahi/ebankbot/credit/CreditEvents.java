package net.farahi.ebankbot.credit;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class CreditEvents {
    private final JdbcTemplate jdbc;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    public CreditEvents(JdbcTemplate jdbc, KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.jdbc = jdbc;
        this.kafka = kafka;
        this.json = json;
    }

    void record(String type, CreditService.Application application) {
        UUID id = UUID.randomUUID();
        Event event = new Event(id, type, application.reference(), application.clientId(),
                application.status(), application.channel());
        jdbc.update("INSERT INTO credit_outbox(id,reference,payload) VALUES (?,?,?)",
                id, application.reference(), json.writeValueAsString(event));
    }

    @Scheduled(fixedDelay = 2000)
    void publishCommittedEvents() {
        var pending = jdbc.query(
                "SELECT id,reference,payload FROM credit_outbox ORDER BY created_at,id LIMIT 50",
                (rs, index) -> new Pending(rs.getObject(1, UUID.class), rs.getString(2), rs.getString(3)));
        for (Pending message : pending) {
            try {
                kafka.send("ebank.credit.events", message.reference(), message.payload()).get(5, TimeUnit.SECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException exception) {
                LoggerFactory.getLogger(CreditEvents.class).warn("Publication Kafka reportée", exception);
                return;
            }
            jdbc.update("DELETE FROM credit_outbox WHERE id=?", message.id());
        }
    }

    public record Event(UUID id, String type, String reference, String subject, String status, String channel) {}
    private record Pending(UUID id, String reference, String payload) {}
}
