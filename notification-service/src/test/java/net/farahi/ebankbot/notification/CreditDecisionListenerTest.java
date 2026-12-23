package net.farahi.ebankbot.notification;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import tools.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;

class CreditDecisionListenerTest {
    @Test
    void replaysOneDecisionAfterConsumerRestartWithoutDuplicatingOrLeakingIt() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(source);
        var jdbc = new JdbcTemplate(source);
        var json = new ObjectMapper();
        UUID id = UUID.randomUUID();
        var event = new CreditDecisionListener.Decision(id, "DECIDED", "CR-example", "client-a", "ACCEPTED", "TELEGRAM");
        var created = new CreditDecisionListener.Decision(UUID.randomUUID(), "CREATED", "CR-example", "client-a", "PENDING", "TELEGRAM");
        var first = new NotificationService(jdbc);
        var firstListener = new CreditDecisionListener(first, json);
        firstListener.consume(json.writeValueAsString(created));
        assertThat(first.mine("client-a")).isEmpty();
        firstListener.consume(json.writeValueAsString(event));
        var restarted = new NotificationService(jdbc);
        new CreditDecisionListener(restarted, json).consume(json.writeValueAsString(event));
        assertThat(restarted.mine("client-a")).extracting(NotificationService.Notification::id).containsExactly(id);
        assertThat(restarted.mine("client-b")).isEmpty();
    }
}
