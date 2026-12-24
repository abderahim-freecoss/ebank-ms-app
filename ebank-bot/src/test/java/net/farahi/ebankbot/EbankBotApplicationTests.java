package net.farahi.ebankbot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {"spring.ai.mcp.client.enabled=false", "spring.ai.openai.api-key=test", "eureka.client.enabled=false", "spring.datasource.url=jdbc:h2:mem:telegram-test"})
class EbankBotApplicationTests {

    @MockitoBean ToolCallbackProvider tools;

    @Test
    void contextLoads() {
    }

}
