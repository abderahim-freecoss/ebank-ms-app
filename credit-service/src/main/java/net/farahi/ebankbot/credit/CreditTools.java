package net.farahi.ebankbot.credit;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CreditTools {
    private final CreditService credits;
    private final byte[] serviceSecret;

    public CreditTools(CreditService credits, @Value("${ebank.telegram.mcp-secret}") String secret) {
        this.credits = credits;
        this.serviceSecret = secret.getBytes(StandardCharsets.UTF_8);
    }

    @McpTool(name = "submit_telegram_credit", description = "Submit a credit request confirmed by a linked Telegram client")
    public String submit(String serviceKey, String subject, BigDecimal amount, int months, long updateId) {
        authorize(serviceKey);
        return credits.createTelegram(subject, amount, months, updateId).reference();
    }

    @McpTool(name = "track_telegram_credit", description = "Look up a linked Telegram client's own credit status")
    public String track(String serviceKey, String subject, String reference) {
        authorize(serviceKey);
        return credits.mineByReference(subject, reference).status();
    }

    private void authorize(String supplied) {
        if (serviceSecret.length < 32 || supplied == null
                || !MessageDigest.isEqual(serviceSecret, supplied.getBytes(StandardCharsets.UTF_8))) {
            throw new IllegalArgumentException("Service Telegram non autorisé.");
        }
    }
}
