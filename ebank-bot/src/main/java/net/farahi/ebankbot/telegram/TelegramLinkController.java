package net.farahi.ebankbot.telegram;

import net.farahi.ebankbot.credit.JwtRoles;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/telegram")
public class TelegramLinkController {
    private final TelegramLinkService links;
    public TelegramLinkController(TelegramLinkService links) { this.links = links; }

    @GetMapping("/link")
    public TelegramLinkService.LinkStatus link(@AuthenticationPrincipal Jwt jwt) {
        JwtRoles.require(jwt, "CLIENT");
        return links.status(jwt.getSubject());
    }

    @PostMapping("/link-code")
    public TelegramLinkService.PairingCode code(@AuthenticationPrincipal Jwt jwt) {
        JwtRoles.require(jwt, "CLIENT");
        return links.createPairingCode(jwt.getSubject());
    }

    @DeleteMapping("/link")
    public void unlink(@AuthenticationPrincipal Jwt jwt) {
        JwtRoles.require(jwt, "CLIENT");
        links.unlink(jwt.getSubject());
    }
}
