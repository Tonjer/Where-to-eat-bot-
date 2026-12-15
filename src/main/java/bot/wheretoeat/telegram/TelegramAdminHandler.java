package bot.wheretoeat.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import bot.wheretoeat.i18n.Localization;
import bot.wheretoeat.model.Restaurant;
import bot.wheretoeat.model.Review;
import bot.wheretoeat.service.RestaurantService;
import bot.wheretoeat.service.ReviewService;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TelegramAdminHandler {

    private static final Logger log = LoggerFactory.getLogger(TelegramAdminHandler.class);

    private final ReviewService reviewService;
    private final RestaurantService restaurantService;
    private final Set<Long> adminIds;

    public TelegramAdminHandler(
            ReviewService reviewService,
            Set<Long> adminIds
    ) {
        this(reviewService, null, adminIds);
    }

    public TelegramAdminHandler(
            ReviewService reviewService,
            RestaurantService restaurantService,
            Set<Long> adminIds
    ) {
        this.reviewService = reviewService;
        this.restaurantService = restaurantService;
        this.adminIds = adminIds;
    }

    public boolean isAdmin(long userId) {
        return adminIds.contains(userId);
    }

    public boolean isAdminCommand(String command) {
        return "/admin".equals(command)
                || "/pending".equals(command)
                || "/approve".equals(command)
                || "/reject".equals(command)
                || "/add_restaurant".equals(command);
    }

    public BotResponse handleAdminCommand(
            long userId,
            ParsedCommand parsed,
            Locale locale
    ) {
        String command = parsed.getCommand();

        if (!isAdminCommand(command)) {
            return null;
        }

        if (!isAdmin(userId)) {

            log.warn("Отклонена попытка доступа к административной команде user_id={}", userId);

            return BotResponse.ofText(Localization.get("admin.access.denied", locale));
        }

        log.info("Администратор user_id={} вызвал команду {}", userId, command);

        String args = parsed.getArguments();

        switch (command) {

            case "/admin":
                return BotResponse.ofText(
                        Localization.get("admin.title", locale)
                                + "\n\n"
                                + Localization.get("admin.pending.command", locale)
                                + "\n"
                                + Localization.get("admin.approve.command", locale)
                                + "\n"
                                + Localization.get("admin.reject.command", locale)
                                + "\n"
                                + Localization.get("admin.add.command", locale)
                );

            case "/pending":
                return getPendingReviewsResponse(locale);

            case "/approve":
                if (args.isEmpty()) {
                    return BotResponse.ofText(
                            Localization.get("admin.id.required.approve", locale)
                    );
                }

                return BotResponse.ofText(
                        approveReview(args.split("\\s+")[0], locale)
                );

            case "/reject":
                if (args.isEmpty()) {
                    return BotResponse.ofText(
                            Localization.get("admin.id.required.reject", locale)
                    );
                }

                return BotResponse.ofText(
                        rejectReview(args.split("\\s+")[0], locale)
                );

            case "/add_restaurant":
                if (args.isEmpty()) {
                    return BotResponse.ofText(
                            Localization.get("admin.add.format", locale)
                    );
                }

                return BotResponse.ofText(
                        addRestaurant(args, locale)
                );

            default:
                return null;
        }
    }

    private BotResponse getPendingReviewsResponse(Locale locale) {

        List<Review> reviews = reviewService.getPendingReviews();

        if (reviews.isEmpty()) {
            return BotResponse.ofText(
                    Localization.get("admin.pending.empty", locale)
            );
        }

        List<BotResponse.OutgoingMessage> messages = new ArrayList<>();

        for (Review review : reviews) {

            String username = review.getUsername();

            if (username == null || username.isBlank()) {
                username = Localization.get("review.user", locale);
            }

            String text = Localization.get("admin.pending.title", locale)
                    + "\n\n"
                    + Localization.get("admin.review.id", locale)
                    + ": " + review.getId() + "\n"
                    + Localization.get("admin.restaurant.id", locale)
                    + ": " + review.getRestaurantId() + "\n"
                    + Localization.get("admin.author", locale)
                    + ": " + username + "\n"
                    + Localization.get("admin.rating", locale)
                    + ": " + review.getRating() + "/5\n"
                    + Localization.get("admin.review.text", locale)
                    + ": " + review.getText();

            InlineKeyboardButton approveButton =
                    new InlineKeyboardButton(
                            Localization.get("admin.approve.button", locale)
                    );

            approveButton.setCallbackData(
                    "approve:" + review.getId()
            );

            InlineKeyboardButton rejectButton =
                    new InlineKeyboardButton(
                            Localization.get("admin.reject.button", locale)
                    );

            rejectButton.setCallbackData(
                    "reject:" + review.getId()
            );

            InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();

            keyboard.setKeyboard(
                    List.of(List.of(approveButton, rejectButton))
            );

            messages.add(
                    new BotResponse.OutgoingMessage(text, keyboard)
            );
        }

        return BotResponse.ofMessages(messages);
    }

    private String addRestaurant(
            String rawArgs,
            Locale locale
    ) {
        if (restaurantService == null) {
            return Localization.get("admin.service.disabled", locale);
        }

        String[] fields = rawArgs.split("\\|");

        if (fields.length != 5) {
            return Localization.get("admin.add.format.invalid", locale);
        }

        try {
            String name = fields[0].trim();
            String address = fields[1].trim();
            String cuisine = fields[2].trim();

            List<String> dishes = Arrays.stream(fields[3].split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();

            int averageCheck = Integer.parseInt(fields[4].trim());

            Restaurant saved = restaurantService.addRestaurant(
                    name,
                    address,
                    cuisine,
                    dishes,
                    averageCheck
            );

            return Localization.get(
                    "admin.add.success",
                    locale,
                    saved.getId()
            );

        } catch (NumberFormatException e) {
            return Localization.get("admin.add.price.invalid", locale);

        } catch (RuntimeException e) {

            log.error("Ошибка добавления ресторана администратором", e);

            return Localization.get("admin.add.error", locale, Localization.describe(e, locale));
        }
    }

    public String handleCallback(
            long userId,
            String callbackData,
            Locale locale
    ) {
        if (!isAdmin(userId)) {
            return Localization.get("admin.access.moderation", locale);
        }

        if (callbackData == null) {
            return Localization.get("admin.callback.invalid", locale);
        }

        String[] parts = callbackData.split(":", 2);

        if (parts.length != 2) {
            return Localization.get("admin.callback.data", locale);
        }

        String action = parts[0];
        String reviewId = parts[1];

        if (action.equals("approve")) {
            return approveReview(reviewId, locale);
        }

        if (action.equals("reject")) {
            return rejectReview(reviewId, locale);
        }

        return Localization.get("admin.callback.unknown", locale);
    }

    private String approveReview(
            String reviewId,
            Locale locale
    ) {
        try {
            boolean approved = reviewService.approveReview(reviewId);

            if (!approved) {
                return Localization.get("admin.review.processed", locale);
            }

            log.info("Отзыв одобрен: review_id={}", reviewId);

            return Localization.get("admin.approve.success", locale);

        } catch (IllegalArgumentException e) {
            return Localization.get(
                    "admin.approve.error",
                    locale,
                    Localization.describe(e, locale)
            );

        } catch (RuntimeException e) {

            log.error("Ошибка сохранения решения по отзыву review_id={}", reviewId, e);

            return Localization.get("admin.storage.error", locale);
        }
    }

    private String rejectReview(
            String reviewId,
            Locale locale
    ) {
        try {
            boolean rejected = reviewService.rejectReview(reviewId);

            if (!rejected) {
                return Localization.get("admin.review.processed", locale);
            }

            log.info("Отзыв отклонён: review_id={}", reviewId);

            return Localization.get("admin.reject.success", locale);

        } catch (IllegalArgumentException e) {
            return Localization.get(
                    "admin.reject.error",
                    locale,
                    Localization.describe(e, locale)
            );

        } catch (RuntimeException e) {

            log.error("Ошибка сохранения решения по отзыву review_id={}", reviewId, e);

            return Localization.get("admin.storage.error", locale);
        }
    }
}
