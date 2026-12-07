package bot.wheretoeat.config;

import bot.wheretoeat.model.Restaurant;

import bot.wheretoeat.model.Review;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration();

            configuration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");

            configuration.setProperty("hibernate.connection.url", System.getenv("DB_URL"));

            configuration.setProperty("hibernate.connection.username", System.getenv("DB_USERNAME"));

            configuration.setProperty("hibernate.connection.password", System.getenv("DB_PASSWORD"));

            configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");

            configuration.setProperty("hibernate.hbm2ddl.auto", "update");

            configuration.setProperty("hibernate.show_sql", "true");

            configuration.addAnnotatedClass(Restaurant.class);

            configuration.addAnnotatedClass(Review.class);

            return configuration.buildSessionFactory();

        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        SESSION_FACTORY.close();
    }
}
