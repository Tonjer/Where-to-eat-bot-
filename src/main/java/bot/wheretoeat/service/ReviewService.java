package bot.wheretoeat.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import bot.wheretoeat.model.Review;
import bot.wheretoeat.model.ReviewStatus;
import bot.wheretoeat.repository.RestaurantRepository;
import bot.wheretoeat.repository.ReviewRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);

    public static final int MAX_REVIEW_TEXT_LENGTH = 1000;

    private final ReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;

    public ReviewService(ReviewRepository reviewRepository, RestaurantRepository restaurantRepository) {
        this.reviewRepository = reviewRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public void addReview(
            String restaurantId,
            long telegramUserId,
            String username,
            int rating,
            String text
    ) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Оценка должна быть от 1 до 5");
        }

        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Текст отзыва не может быть пустым");
        }

        String trimmedText = text.trim();
        if (trimmedText.length() > MAX_REVIEW_TEXT_LENGTH) {
            throw new IllegalArgumentException("Текст отзыва не может превышать " + MAX_REVIEW_TEXT_LENGTH + " символов");
        }
        if (restaurantId == null || restaurantRepository.findById(restaurantId) == null) {
            throw new IllegalArgumentException("Ресторан не найден");
        }

        Review review = new Review(
                UUID.randomUUID().toString(),
                restaurantId,
                telegramUserId,
                username,
                rating,
                trimmedText,
                ReviewStatus.PENDING,
                System.currentTimeMillis()
        );

        reviewRepository.save(review);
        log.info("Добавлен отзыв: review_id={}, restaurant_id={}, user_id={}",
                review.getId(), restaurantId, telegramUserId);
    }

    public List<Review> getApprovedReviews(String restaurantId) {
        return reviewRepository.findAll().stream()
                .filter(review -> review.getRestaurantId().equals(restaurantId))
                .filter(review -> review.getStatus() == ReviewStatus.APPROVED)
                .collect(Collectors.toList());
    }

    public List<Review> getPendingReviews() {
        return reviewRepository.findAll().stream()
                .filter(review -> review.getStatus() == ReviewStatus.PENDING)
                .collect(Collectors.toList());
    }

    public synchronized boolean approveReview(String reviewId) {
        return changePendingReviewStatus(reviewId, ReviewStatus.APPROVED);
    }

    public synchronized boolean rejectReview(String reviewId) {
        return changePendingReviewStatus(reviewId, ReviewStatus.REJECTED);
    }

    private boolean changePendingReviewStatus(String reviewId, ReviewStatus targetStatus) {
        Review review = reviewRepository.findById(reviewId);
        if (review == null) {
            throw new IllegalArgumentException("Отзыв не найден");
        }
        if (review.getStatus() != ReviewStatus.PENDING) {
            return false;
        }

        Review updatedCopy = review.copyWithStatus(targetStatus);
        reviewRepository.update(updatedCopy);
        log.info("Изменён статус отзыва: review_id={}, status={}", reviewId, targetStatus);
        return true;
    }

    public double getAverageRating(String restaurantId) {
        List<Review> reviews = getApprovedReviews(restaurantId);

        if (reviews.isEmpty()) {
            return 0.0;
        }

        return reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
    }
}