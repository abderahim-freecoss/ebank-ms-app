package net.farahi.ebankbot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"spring.ai.mcp.client.enabled=false", "spring.ai.openai.api-key=test", "eureka.client.enabled=false", "spring.datasource.url=jdbc:h2:mem:telegram-test"})
class EbankBotApplicationTests {


    @Test
    void contextLoads() {
    }

}
