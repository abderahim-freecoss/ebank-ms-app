package net.farahi.ebankbot.telegram;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.User;

@Component
public class TelegramCreditCommands {
    private final TelegramLinkService links;
    private final String url;
    private final String secret;
    private final Map<Long, Draft> drafts = new ConcurrentHashMap<>();

    public TelegramCreditCommands(TelegramLinkService links, @Value("${ebank.telegram.mcp-url}") String url,
                                  @Value("${ebank.telegram.mcp-secret}") String secret) {
        this.links = links;
        this.url = url;
        this.secret = secret;
    }

    Optional<String> handle(User user, String message, long updateId) {
        String[] parts = message.strip().split("\s+");
        String command = parts[0].split("@", 2)[0];
        if (!java.util.Set.of("/link", "/credit", "/confirmer_credit", "/annuler_credit", "/suivi").contains(command))
            return Optional.empty();
        long id = user.getId();
        if (command.equals("/link")) {
            drafts.remove(id);
            return Optional.of(parts.length == 2
                    ? links.link(parts[1], id, user.getUserName(), user.getFirstName(), user.getLastName()).message()
                    : "Générez un code dans Angular et envoyez /link CODE.");
        }
        var link = links.findByTelegramId(id);
        if (link.isEmpty()) return Optional.of("Reliez votre compte depuis Angular avec /link CODE.");
        try {
            return Optional.of(switch (command) {
                case "/credit" -> draft(id, parts, link.get().subject());
                case "/confirmer_credit" -> confirm(id, link.get().subject(), updateId);
                case "/annuler_credit" -> {
                    drafts.remove(id);
                    yield "Brouillon annulé.";
                }
                case "/suivi" -> parts.length == 2
                        ? "Statut : " + call("track_telegram_credit", link.get().subject(), Map.of("reference", parts[1]))
                        : "Format : /suivi REFERENCE";
                default -> throw new IllegalStateException();
            });
        } catch (NumberFormatException error) {
            return Optional.of("Format : /credit MONTANT MOIS.");
        } catch (RuntimeException error) {
            return Optional.of("Le service crédit n’a pas confirmé l’opération. Vérifiez votre espace eBank avant de réessayer.");
        }
    }

    private String draft(long id, String[] parts, String subject) {
        if (parts.length != 3) return "Format : /credit MONTANT MOIS.";
        BigDecimal amount = new BigDecimal(parts[1]);
        int months = Integer.parseInt(parts[2]);
        if (amount.signum() <= 0 || amount.scale() > 2 || months <= 0)
            return "Saisissez un montant positif avec au plus deux décimales et une durée positive.";
        drafts.entrySet().removeIf(entry -> !entry.getValue().expires().isAfter(Instant.now()));
        drafts.put(id, new Draft(subject, amount, months, Instant.now().plus(Duration.ofMinutes(10))));
        return "Demande de " + amount.toPlainString() + " sur " + months
                + " mois. Envoyez /confirmer_credit pour déposer la demande ou /annuler_credit.";
    }

    private String confirm(long id, String subject, long updateId) {
        Draft draft = drafts.remove(id);
        if (draft == null || !subject.equals(draft.subject()) || !draft.expires().isAfter(Instant.now()))
            return "Aucune demande à confirmer. Utilisez /credit MONTANT MOIS.";
        return "Référence : " + call("submit_telegram_credit", subject,
                Map.of("amount", draft.amount(), "months", draft.months(), "updateId", updateId));
    }

    private String call(String tool, String subject, Map<String, Object> inputs) {
        if (secret.length() < 32) throw new IllegalStateException("Service MCP non configuré.");
        Map<String, Object> args = new HashMap<>(inputs);
        args.put("serviceKey", secret);
        args.put("subject", subject);
        var transport = HttpClientStreamableHttpTransport.builder(url).endpoint("/mcp").build();
        try (var client = McpClient.sync(transport).requestTimeout(Duration.ofSeconds(8)).build()) {
            client.initialize();
            var reply = client.callTool(new CallToolRequest(tool, args));
            if (Boolean.TRUE.equals(reply.isError())) throw new IllegalStateException("Outil MCP indisponible.");
            return reply.content().stream().filter(TextContent.class::isInstance).map(TextContent.class::cast)
                    .map(TextContent::text).findFirst().orElseThrow();
        }
    }

    private record Draft(String subject, BigDecimal amount, int months, Instant expires) {}
}
