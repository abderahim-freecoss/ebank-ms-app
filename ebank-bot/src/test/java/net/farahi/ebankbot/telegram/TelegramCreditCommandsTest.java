package net.farahi.ebankbot.telegram;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.User;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TelegramCreditCommandsTest {
    @Test
    void draftAndCancellationNeverContactCreditService() {
        var links = mock(TelegramLinkService.class);
        var user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(links.findByTelegramId(1L)).thenReturn(Optional.of(
                new TelegramLinkService.Link("client-a", 1, null, null, null, Instant.now())));
        var commands = new TelegramCreditCommands(links, "http://invalid.example", "");
        assertThat(commands.handle(user, "/credit 10000 24", 1).orElseThrow()).contains("/confirmer_credit");
        assertThat(commands.handle(user, "/annuler_credit", 2).orElseThrow()).contains("annulé");
        assertThat(commands.handle(user, "/confirmer_credit", 3).orElseThrow()).contains("Aucune demande");
    }
}
