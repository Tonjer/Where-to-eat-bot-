package bot.wheretoeat.repository;

import bot.wheretoeat.config.HibernateUtil;
import bot.wheretoeat.filter.Filter;
import bot.wheretoeat.model.Restaurant;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class HibernateRestaurantRepository implements RestaurantRepository {
    @Override
    public List<Restaurant> findAll() {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Restaurant", Restaurant.class).getResultList();
        }
    }

    @Override
    public List<Restaurant> findByFilter(Filter filter) {

        if (filter == null) {
            return findAll();
        }
        return findAll().stream().filter(filter::matches).collect(Collectors.toList());
    }

    @Override
    public Restaurant findById(String id) {

        if (id == null) {
            return null;
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.get(Restaurant.class, id);
        }
    }

    @Override
    public List<String> getAllCuisines() {

        TreeSet<String> cuisines = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        for (Restaurant restaurant : findAll()) {
            if (restaurant.getCuisineRu() != null) {
                cuisines.add(restaurant.getCuisineRu());
            }
        }

        return new ArrayList<>(cuisines);
    }

    @Override
    public List<String> getAllDishes() {

        TreeSet<String> dishes = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        for (Restaurant restaurant : findAll()) {
            if (restaurant.getDishesRu() != null) {
                dishes.addAll(restaurant.getDishesRu());
            }
        }

        return new ArrayList<>(dishes);
    }

    @Override
    public void save(Restaurant restaurant) {

        if (restaurant == null) {
            throw new IllegalArgumentException("Ресторан не может быть null");
        }

        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            session.merge(restaurant);

            transaction.commit();

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException("Ошибка при сохранении ресторана", e);
        }
    }
}
