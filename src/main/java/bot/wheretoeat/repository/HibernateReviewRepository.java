package bot.wheretoeat.repository;

import bot.wheretoeat.config.HibernateUtil;
import bot.wheretoeat.model.Review;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class HibernateReviewRepository implements ReviewRepository {

    @Override
    public List<Review> findAll(){
        try(Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Review", Review.class).getResultList();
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

        } catch (Exception e) {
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

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        }
    }
}