package bot.wheretoeat.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import bot.wheretoeat.i18n.Localization;
import bot.wheretoeat.model.Restaurant;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class TelegramCommandHandler {

    private static final Logger log = LoggerFactory.getLogger(TelegramCommandHandler.class);

    private static final long SESSION_TTL_MILLIS =
            TimeUnit.MINUTES.toMillis(30);

    private final TelegramHelpHandler helpHandler;
    private final TelegramRestaurantHandler restaurantHandler;
    private final TelegramFilterHandler filterHandler;
    private final TelegramReviewHandler reviewHandler;
    private final TelegramAdminHandler adminHandler;
    private final String botUsername;

    private final Map<UserSession.SessionKey, UserSession> sessions = new ConcurrentHashMap<>();

    private final Map<Long, String> savedLanguages = new ConcurrentHashMap<>();

    public TelegramCommandHandler(
            TelegramHelpHandler helpHandler,
            TelegramRestaurantHandler restaurantHandler,
            TelegramFilterHandler filterHandler,
            TelegramReviewHandler reviewHandler,
            TelegramAdminHandler adminHandler
    ) {
        this(
                helpHandler,
                restaurantHandler,
                filterHandler,
                reviewHandler,
                adminHandler,
                "Where_ToEat_bot"
        );
    }

    public TelegramCommandHandler(
            TelegramHelpHandler helpHandler,
            TelegramRestaurantHandler restaurantHandler,
            TelegramFilterHandler filterHandler,
            TelegramReviewHandler reviewHandler,
            TelegramAdminHandler adminHandler,
            String botUsername
    ) {
        this.helpHandler = helpHandler;
        this.restaurantHandler = restaurantHandler;
        this.filterHandler = filterHandler;
        this.reviewHandler = reviewHandler;
        this.adminHandler = adminHandler;
        this.botUsername = botUsername;
    }

    public Locale resolveLocale(long userId, String telegramLanguageCode) {
        String saved = savedLanguages.get(userId);
        return Localization.getLocale(saved != null ? saved : telegramLanguageCode);
    }

    public BotResponse routeMessage(
            long chatId,
            long userId,
            String username,
            String text,
            String languageCode
    ) {
        Locale defaultLocale = resolveLocale(userId, languageCode);

        if (text == null || text.isBlank()) {
            return BotResponse.ofText(
                    Localization.get("help.hint", defaultLocale)
            );
        }

        ParsedCommand parsed = ParsedCommand.parse(text);

        if (parsed.isCommand()) {
            log.info("Получена команда: {}", parsed.getCommand());
        }

        if (parsed.isCommand()
                && parsed.isAddressedToOtherBot(botUsername)) {
            return BotResponse.empty();
        }

        UserSession session = getOrCreateSession(chatId, userId);

        synchronized (session) {

            if (session.getLocale() == null) {
                session.setLocale(defaultLocale);
            }

            Locale locale = session.getLocale();

            if (parsed.isCommand()) {

                String cmd = parsed.getCommand();

                if ("/language".equals(cmd)) {
                    return createLanguageMenu(locale);
                }

                if ("/help".equals(cmd)) {
                    return BotResponse.ofText(
                            helpHandler.getHelpMessage(locale)
                    );
                }

                if ("/cancel".equals(cmd)) {

                    boolean wasWritingReview = session.isWritingReview();

                    session.cancelCurrentStep();

                    return BotResponse.ofText(
                            Localization.get(
                                    wasWritingReview
                                            ? "error.cancel.review"
                                            : "error.cancel",
                                    locale
                            )
                                    + "\n"
                                    + Localization.get("error.cancel.hint", locale)
                    );
                }
            }

            if (parsed.isCommand()
                    && adminHandler.isAdminCommand(parsed.getCommand())) {

                return adminHandler.handleAdminCommand(
                        userId,
                        parsed,
                        locale
                );
            }

            if (session.isWritingReview()) {

                if (parsed.isCommand()) {
                    return BotResponse.ofText(
                            Localization.get("error.finish.review", locale)
                    );
                }

                return BotResponse.ofText(
                        reviewHandler.handleReviewStep(
                                session,
                                userId,
                                username,
                                parsed.getRawText(),
                                locale
                        )
                );
            }

            if (parsed.isCommand()) {

                return switch (parsed.getCommand()) {

                    case "/start" ->
                            BotResponse.ofText(
                                    helpHandler.getStartMessage(locale)
                            );

                    case "/all" ->
                            BotResponse.ofText(
                                    restaurantHandler.getAllRestaurantsMessage(locale)
                            );

                    case "/reviews" ->
                            BotResponse.ofText(
                                    reviewHandler.handleReviewsCommand(
                                            parsed.getArguments(),
                                            locale
                                    )
                            );

                    case "/write_review" ->
                            BotResponse.ofText(
                                    reviewHandler.startReview(
                                            session,
                                            parsed.getArguments(),
                                            locale
                                    )
                            );

                    case "/filters", "/cuisine", "/dish",
                         "/price", "/search", "/reset" ->

                            filterHandler.handleCommand(
                                    session,
                                    parsed,
                                    locale
                            );

                    default ->
                            BotResponse.ofText(
                                    helpHandler.getUnknownCommandMessage(locale)
                            );
                };
            }

            return filterHandler.handleStepInput(
                    session,
                    parsed.getRawText(),
                    locale
            );
        }
    }

    private BotResponse createLanguageMenu(Locale locale) {

        InlineKeyboardButton russianButton =
                new InlineKeyboardButton(
                        Localization.get("language.ru", locale)
                );

        russianButton.setCallbackData("language:ru");

        InlineKeyboardButton englishButton =
                new InlineKeyboardButton(
                        Localization.get("language.en", locale)
                );

        englishButton.setCallbackData("language:en");

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();

        keyboard.setKeyboard(
                List.of(
                        List.of(russianButton),
                        List.of(englishButton)
                )
        );

        return BotResponse.ofMessage(
                Localization.get("language.choose", locale),
                keyboard
        );
    }

    public BotResponse routeCallback(
            long chatId,
            long userId,
            String callbackData,
            String languageCode
    ) {
        if (callbackData == null || callbackData.isBlank()) {
            return BotResponse.ofCallback(
                    Localization.get(
                            "admin.callback.invalid",
                            resolveLocale(userId, languageCode)
                    )
            );
        }

        String callbackAction = callbackData.contains(":") ? callbackData.substring(0, callbackData.indexOf(':')) : callbackData;

        log.debug("Обработка callback-действия: {}", callbackAction);

        UserSession session = getOrCreateSession(chatId, userId);

        synchronized (session) {

            if (session.getLocale() == null) {
                session.setLocale(resolveLocale(userId, languageCode));
            }

            // Ручное переключение языка
            if (callbackData.startsWith("language:")) {

                String language = callbackData.substring(
                        "language:".length()
                );

                if (language.equals("ru")) {
                    session.setLocale(
                            Locale.forLanguageTag("ru")
                    );
                } else if (language.equals("en")) {
                    session.setLocale(Locale.ENGLISH);
                } else {
                    return BotResponse.ofCallback(
                            Localization.get(
                                    "admin.callback.invalid",
                                    session.getLocale()
                            )
                    );
                }

                savedLanguages.put(userId, language);

                Locale newLocale = session.getLocale();

                return BotResponse.ofCallbackAndMessages(
                        Localization.get("language.changed", newLocale),
                        List.of(
                                new BotResponse.OutgoingMessage(
                                        Localization.get(
                                                "language.changed",
                                                newLocale
                                        )
                                )
                        )
                );
            }

            Locale locale = session.getLocale();

            // Оставление отзыва из карточки ресторана
            if (callbackData.startsWith("restaurant_review:")) {

                String restaurantId = callbackData.substring(
                        "restaurant_review:".length()
                );

                List<Restaurant> lastResults =
                        session.getLastSearchResults();

                if (lastResults.isEmpty()) {
                    String msg = Localization.get(
                            "restaurant.review.search_first",
                            locale
                    );

                    return BotResponse.ofCallbackAndMessages(
                            msg,
                            List.of(new BotResponse.OutgoingMessage(msg))
                    );
                }

                boolean restaurantWasFound = lastResults.stream()
                        .anyMatch(r -> restaurantId.equals(r.getId()));

                if (!restaurantWasFound) {

                    String msg = Localization.get(
                            "review.not.found",
                            locale
                    );

                    return BotResponse.ofCallbackAndMessages(
                            msg,
                            List.of(new BotResponse.OutgoingMessage(msg))
                    );
                }

                String startText = reviewHandler.startReview(
                        session,
                        restaurantId,
                        locale
                );

                return BotResponse.ofCallbackAndMessages(
                        Localization.get("restaurant.review.opening", locale),
                        List.of(
                                new BotResponse.OutgoingMessage(startText)
                        )
                );
            }

            // Кнопки административной панели
            String adminCallbackAnswer = adminHandler.handleCallback(
                    userId,
                    callbackData,
                    locale
            );

            return BotResponse.ofCallback(adminCallbackAnswer);
        }
    }

    private UserSession getOrCreateSession(
            long chatId,
            long userId
    ) {
        long now = System.currentTimeMillis();

        sessions.entrySet().removeIf(
                entry -> entry.getValue().isExpired(
                        now,
                        SESSION_TTL_MILLIS
                )
        );

        UserSession.SessionKey key =
                new UserSession.SessionKey(chatId, userId);

        UserSession session = sessions.computeIfAbsent(
                key,
                k -> new UserSession()
        );

        session.touch(now);

        return session;
    }
}
