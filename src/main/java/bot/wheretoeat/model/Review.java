package bot.wheretoeat.model;

import jakarta.persistence.*;


@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

    @Column(name = "restaurant_id", nullable = false)
    private String restaurantId;

    @Column(name = "telegram_user_id", nullable = false)
    private long telegramUserId;

    private String username;

    @Column(nullable = false)
    private int rating;

    @Column(columnDefinition = "TEXT")
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewStatus status;

    @Column(name = "created_at", nullable = false)
    private long createdAt;

    public Review() {
    }

    public Review(String id, String restaurantId,
                  long telegramUserId, String username,
                  int rating, String text,
                  ReviewStatus status, long createdAt) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.telegramUserId = telegramUserId;
        this.username = username;
        this.rating = rating;
        this.text = text;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Review copy() {
        return new Review(id, restaurantId, telegramUserId, username, rating, text, status, createdAt);
    }

    public Review copyWithStatus(ReviewStatus newStatus) {
        return new Review(id, restaurantId, telegramUserId, username, rating, text, newStatus, createdAt);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(String restaurantId) {
        this.restaurantId = restaurantId;
    }

    public long getTelegramUserId() {
        return telegramUserId;
    }

    public void setTelegramUserId(long telegramUserId) {
        this.telegramUserId = telegramUserId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public ReviewStatus getStatus() {
        return status;
    }

    public void setStatus(ReviewStatus status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
