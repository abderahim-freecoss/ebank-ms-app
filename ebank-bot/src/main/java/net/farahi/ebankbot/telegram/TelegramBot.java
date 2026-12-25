package net.farahi.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import net.farahi.ebankbot.agents.EbankAIAgent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.generics.BotSession;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class TelegramBot extends TelegramLongPollingBot {
    @Value("${telegram.token}")
    private String telegramBotToken;

    @Value("${telegram.username}")
    private String telegramBotUsername;

    private final EbankAIAgent aiAgent;

    private final TelegramCreditCommands creditCommands;

    public TelegramBot(EbankAIAgent aiAgent, TelegramCreditCommands creditCommands) {
        this.aiAgent = aiAgent;
        this.creditCommands = creditCommands;
    }

    private BotSession session;

    @PostConstruct
    void startPolling() throws TelegramApiException {
        session = new TelegramBotsApi(DefaultBotSession.class).registerBot(this);
    }

    @PreDestroy
    void stopPolling() {
        if (session != null) session.stop();
    }

    @Override
    public String getBotUsername() {
        return telegramBotUsername;
    }

    @Override
    public String getBotToken() {
        return telegramBotToken;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update == null || !update.hasMessage() || update.getMessage().getChatId() == null) {
            return;
        }

        String messageText = update.getMessage().getText();
        if (messageText == null || messageText.isBlank()) {
            return;
        }

        long chatId = update.getMessage().getChatId();
        try {
            if (update.getMessage().getChat().isUserChat() && update.getMessage().getFrom() != null) {
                var credit = creditCommands.handle(update.getMessage().getFrom(), messageText, update.getUpdateId());
                if (credit.isPresent()) {
                    sendTextMessage(chatId, credit.get());
                    return;
                }
            } else if (messageText.startsWith("/")) {
                return;
            }
            sendTypingQuestion(chatId);
            String answer = aiAgent.chat(messageText);
            sendTextMessage(chatId, answer == null ? "Je ne sais pas" : answer);
        } catch (TelegramApiException e) {
            throw new IllegalStateException("Unable to respond to Telegram message", e);
        }
    }

    private void sendTextMessage(long chatId, String text) throws TelegramApiException {
        execute(new SendMessage(String.valueOf(chatId), text));
    }

    private void sendTypingQuestion(long chatId) throws TelegramApiException {
        SendChatAction action = new SendChatAction();
        action.setChatId(String.valueOf(chatId));
        action.setAction(ActionType.TYPING);
        execute(action);
    }
}
