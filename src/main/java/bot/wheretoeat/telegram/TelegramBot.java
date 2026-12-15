package bot.wheretoeat.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import bot.wheretoeat.i18n.Localization;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeChat;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Locale;
import java.util.List;

public class TelegramBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);

    private final String botUsername;
    private final TelegramCommandHandler commandHandler;
    private final TelegramMessageSender messageSender;

    public TelegramBot(String botUsername, String botToken, TelegramCommandHandler commandHandler) {
        super(botToken);

        this.botUsername = botUsername;
        this.commandHandler = commandHandler;
        this.messageSender = new TelegramMessageSender(this);
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (update == null) {
            return;
        }

        log.info("Received update_id={}", update.getUpdateId());

        if (update.hasCallbackQuery()) {
            handleCallback(update);
            return;
        }

        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        Message message = update.getMessage();

        if (message.getFrom() == null) {
            return;
        }

        long chatId = message.getChatId();
        long userId = message.getFrom().getId();

        String username = message.getFrom().getUserName();

        if (username == null || username.isBlank()) {
            username = message.getFrom().getFirstName();
        }

        String text = message.getText().trim();

        String languageCode = message.getFrom().getLanguageCode();

        Locale locale = commandHandler.resolveLocale(userId, languageCode);

        try {

            BotResponse response = commandHandler.routeMessage(chatId, userId, username, text, languageCode);

            sendBotResponseMessages(chatId, response);

        } catch (Exception e) {

            log.error("Ошибка при обработке сообщения chat_id={}", chatId, e);

            messageSender.sendMessage(chatId, Localization.get("error.general", locale));
        }
    }

    private void handleCallback(Update update) {

        CallbackQuery callback = update.getCallbackQuery();

        if (callback == null || callback.getFrom() == null) {
            return;
        }

        String callbackId = callback.getId();

        long userId = callback.getFrom().getId();

        Long chatId = callback.getMessage() != null ? callback.getMessage().getChatId() : null;

        String callbackData = callback.getData();

        String languageCode = callback.getFrom().getLanguageCode();

        Locale locale = commandHandler.resolveLocale(userId, languageCode);

        if (chatId == null || callbackData == null) {

            answerCallbackSilently(callbackId, Localization.get("admin.callback.data", locale));

            return;
        }

        String callbackText = null;

        try {

            BotResponse response = commandHandler.routeCallback(chatId, userId, callbackData, languageCode);

            if ("language:ru".equals(callbackData) || "language:en".equals(callbackData)) {

                String selectedLanguage = callbackData.substring("language:".length());

                try {
                    updateCommandsForChat(chatId, selectedLanguage);
                } catch (TelegramApiException e) {
                    System.err.println("Не удалось обновить язык команд Telegram.");
                    e.printStackTrace();
                }
            }

            callbackText = response.getCallbackAnswer();

            sendBotResponseMessages(chatId, response);

        } catch (Exception e) {

            log.error("Ошибка при обработке callback-запроса user_id={}", userId, e);

            callbackText = Localization.get("error.general", locale);

        } finally {

            answerCallbackSilently(callbackId, callbackText);
        }
    }

    private void sendBotResponseMessages(long chatId, BotResponse response) {
        if (response == null) {
            return;
        }

        for (BotResponse.OutgoingMessage msg : response.getMessages()) {
            messageSender.sendMessage(chatId, msg.text(), msg.keyboard());
        }
    }

    private void updateCommandsForChat(long chatId, String language) throws TelegramApiException {

        SetMyCommands setMyCommands = new SetMyCommands();

        BotCommandScopeChat scope = new BotCommandScopeChat();
        scope.setChatId(chatId);

        setMyCommands.setScope(scope);

        if ("ru".equals(language)) {

            setMyCommands.setCommands(List.of(
                    new BotCommand("start", "Запустить бота"),
                    new BotCommand("help", "Справка"),
                    new BotCommand("all", "Все рестораны"),
                    new BotCommand("filters", "Меню фильтров"),
                    new BotCommand("cuisine", "Выбрать кухню"),
                    new BotCommand("dish", "Выбрать блюдо"),
                    new BotCommand("price", "Выбрать средний чек"),
                    new BotCommand("search", "Найти рестораны"),
                    new BotCommand("reviews", "Отзывы о ресторане"),
                    new BotCommand("write_review", "Написать отзыв"),
                    new BotCommand("reset", "Сбросить фильтры"),
                    new BotCommand("cancel", "Отменить выбор"),
                    new BotCommand("admin", "Панель администратора"),
                    new BotCommand("language", "Изменить язык")
            ));

        } else {

            setMyCommands.setCommands(List.of(
                    new BotCommand("start", "Start the bot"),
                    new BotCommand("help", "Help"),
                    new BotCommand("all", "All restaurants"),
                    new BotCommand("filters", "Filter menu"),
                    new BotCommand("cuisine", "Choose cuisine"),
                    new BotCommand("dish", "Choose a dish"),
                    new BotCommand("price", "Choose average price"),
                    new BotCommand("search", "Find restaurants"),
                    new BotCommand("reviews", "Restaurant reviews"),
                    new BotCommand("write_review", "Write a review"),
                    new BotCommand("reset", "Reset filters"),
                    new BotCommand("cancel", "Cancel selection"),
                    new BotCommand("admin", "Admin panel"),
                    new BotCommand("language", "Change language")
            ));
        }

        execute(setMyCommands);
    }

    private void answerCallbackSilently(String callbackId, String answer) {
        if (callbackId == null) {
            return;
        }

        AnswerCallbackQuery answerCallback = new AnswerCallbackQuery();

        answerCallback.setCallbackQueryId(callbackId);

        if (answer != null && !answer.isBlank()) {
            answerCallback.setText(answer);
        }

        answerCallback.setShowAlert(false);

        try {
            execute(answerCallback);

        } catch (Exception e) {

            log.error("Не удалось подтвердить callback-запрос", e);
        }
    }
}
