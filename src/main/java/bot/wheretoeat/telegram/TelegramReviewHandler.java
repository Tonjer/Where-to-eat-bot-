package bot.wheretoeat.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import bot.wheretoeat.i18n.Localization;
import bot.wheretoeat.model.Restaurant;
import bot.wheretoeat.model.Review;
import bot.wheretoeat.service.RestaurantService;
import bot.wheretoeat.service.ReviewService;

import java.util.List;
import java.util.Locale;

public class TelegramReviewHandler {

    private static final Logger log = LoggerFactory.getLogger(TelegramReviewHandler.class);

    private final ReviewService reviewService;
    private final RestaurantService restaurantService;

    public TelegramReviewHandler(
            ReviewService reviewService,
            RestaurantService restaurantService
    ) {
        this.reviewService = reviewService;
        this.restaurantService = restaurantService;
    }

    public String handleReviewsCommand(String arguments, Locale locale) {
        String restaurantId = arguments == null ? "" : arguments.trim();

        if (restaurantId.isEmpty()) {
            return Localization.get("review.id.required", locale)
                    + "\n"
                    + Localization.get("review.id.format", locale);
        }

        Restaurant restaurant = findRestaurant(restaurantId);

        if (restaurant == null) {
            return Localization.get("review.not.found", locale);
        }

        List<Review> reviews =
                reviewService.getApprovedReviews(restaurantId);

        log.debug("Получены опубликованные отзывы: restaurant_id={}, count={}", restaurantId, reviews.size());

        double averageRating =
                reviewService.getAverageRating(restaurantId);

        StringBuilder result = new StringBuilder();

        result.append(
                Localization.get(
                        "review.title",
                        locale,
                        restaurant.getName()
                )
        ).append("\n\n");

        if (reviews.isEmpty()) {
            result.append(
                    Localization.get("review.empty", locale)
            ).append("\n");
        } else {
            String average = String.format(
                    locale,
                    "%.1f",
                    averageRating
            );

            result.append(
                    Localization.get("review.average", locale, average)
            ).append("\n");

            result.append(
                    Localization.get("review.count", locale, reviews.size())
            ).append("\n\n");

            for (Review review : reviews) {

                String username = review.getUsername();

                if (username == null || username.isBlank()) {
                    username = Localization.get("review.user", locale);
                }

                result.append("👤 ").append(username).append("\n");

                result.append(
                        "⭐ "
                ).append(
                        Localization.get(
                                "review.rating",
                                locale,
                                review.getRating()
                        )
                ).append("\n");

                result.append(review.getText()).append("\n\n");
            }
        }

        return result.toString();
    }

    public String startReview(
            UserSession session,
            String arguments,
            Locale locale
    ) {
        String restaurantId =
                arguments == null ? "" : arguments.trim();

        if (restaurantId.isEmpty()) {
            return Localization.get("review.id.required", locale)
                    + "\n"
                    + Localization.get("review.write.format", locale);
        }

        Restaurant restaurant = findRestaurant(restaurantId);

        if (restaurant == null) {
            return Localization.get("review.not.found", locale);
        }

        session.startReview(restaurantId);

        log.info("Начато создание отзыва: restaurant_id={}", restaurantId);

        return Localization.get(
                "review.write.start",
                locale,
                restaurant.getName()
        ) + "\n\n"
                + Localization.get("review.rating.choose", locale);
    }

    public String handleReviewStep(
            UserSession session,
            long userId,
            String username,
            String text,
            Locale locale
    ) {
        if (session.getStep() == UserSession.Step.REVIEW_RATING) {

            try {
                int rating = Integer.parseInt(text.trim());

                if (rating < 1 || rating > 5) {
                    return Localization.get("review.rating.invalid", locale);
                }

                session.setReviewRating(rating);
                session.setStep(UserSession.Step.REVIEW_TEXT);

                return Localization.get(
                        "review.rating.saved",
                        locale,
                        rating
                ) + "\n\n"
                        + Localization.get("review.text.choose", locale);

            } catch (NumberFormatException e) {
                return Localization.get("review.rating.number", locale);
            }
        }

        if (session.getStep() == UserSession.Step.REVIEW_TEXT) {

            String comment = text.trim();

            if (comment.isEmpty()) {
                return Localization.get("review.text.empty", locale);
            }

            session.setReviewDraftText(comment);

            try {
                reviewService.addReview(
                        session.getReviewRestaurantId(),
                        userId,
                        username,
                        session.getReviewRating(),
                        comment
                );

                log.info("Отзыв отправлен на модерацию: user_id={}", userId);

                session.clearReview();

                return Localization.get("review.thanks", locale)
                        + "\n\n"
                        + Localization.get("review.moderation", locale);

            } catch (IllegalArgumentException e) {
                return Localization.get(
                        "review.save.error",
                        locale,
                        Localization.describe(e, locale)
                ) + "\n"
                        + Localization.get("review.save.retry", locale);

            } catch (RuntimeException e) {

                log.error("Ошибка сохранения отзыва user_id={}", userId, e);

                return Localization.get("review.write.error", locale);
            }
        }

        return null;
    }

    private Restaurant findRestaurant(String restaurantId) {
        return restaurantService.findAll().stream()
                .filter(r -> restaurantId.equals(r.getId()))
                .findFirst()
                .orElse(null);
    }
}
