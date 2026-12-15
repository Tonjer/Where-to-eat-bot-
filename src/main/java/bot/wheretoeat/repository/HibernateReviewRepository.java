package bot.wheretoeat.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import bot.wheretoeat.config.HibernateUtil;
import bot.wheretoeat.model.Review;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class HibernateReviewRepository implements ReviewRepository {

    private static final Logger log = LoggerFactory.getLogger(HibernateReviewRepository.class);

    @Override
    public List<Review> findAll() {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            List<Review> reviews = session.createQuery("FROM Review", Review.class).getResultList();

            log.info("Отзывы загружены: count={}", reviews.size());

            return reviews;
        }
    }

    @Override
    public Review findById(String id) {
        if (id == null) {
            return null;
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Review.class, id);
        }
    }

    @Override
    public void save(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Отзыв не может быть null");
        }

        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            if (session.get(Review.class, review.getId()) != null) {
                throw new IllegalArgumentException("Такой отзыв уже существует");
            }

            session.persist(review);

            transaction.commit();

            log.debug("Отзыв сохранён: review_id={}", review.getId());
        } catch (Exception e) {

            log.error("Ошибка при сохранении отзыва: review_id={}", review.getId(), e);

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }

    @Override
    public void update(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Отзыв не может быть null");
        }

        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Review existing = session.get(Review.class, review.getId());

            if (existing == null) {
                throw new IllegalArgumentException("Отзыв не найден");
            }

            session.merge(review);

            transaction.commit();

            log.debug("Отзыв обновлён: review_id={}", review.getId());

        } catch (Exception e) {

            log.error("Ошибка при обновлении отзыва: review_id={}", review.getId(), e);

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }
}