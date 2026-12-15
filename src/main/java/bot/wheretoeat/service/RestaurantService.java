package bot.wheretoeat.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import bot.wheretoeat.filter.CompositeFilter;
import bot.wheretoeat.filter.CuisineFilter;
import bot.wheretoeat.filter.DishFilter;
import bot.wheretoeat.filter.Filter;
import bot.wheretoeat.filter.PriceFilter;
import bot.wheretoeat.model.Restaurant;
import bot.wheretoeat.repository.RestaurantRepository;
import bot.wheretoeat.util.StringUtilities;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Locale;
import java.util.TreeSet;

public class RestaurantService {

    private static final Logger log = LoggerFactory.getLogger(RestaurantService.class);

    // TODO(refactor P2): Сохранить конкретный сервис как точку поиска; общие правила не переносить в Telegram-handler.
    // Не добавлять интерфейс сервиса, базовые классы и новые обёртки ради формального разделения слоёв.
    private final RestaurantRepository repository;

    public RestaurantService(RestaurantRepository repository) {
        this.repository = repository;
    }

    public List<Restaurant> findAll() {

        List<Restaurant> restaurants = repository.findAll();

        log.debug("Получен список ресторанов: {} записей", restaurants.size());

        return restaurants;
    }

    public List<Restaurant> findByFilter(Filter filter) {

        List<Restaurant> restaurants = repository.findByFilter(filter);

        log.debug("Поиск по фильтру завершён: найдено {} ресторанов", restaurants.size());

        return restaurants;
    }

    public List<Restaurant> search(String cuisine, String dish, int minCheck, int maxCheck) {
        return search(cuisine, dish, minCheck, maxCheck, Locale.forLanguageTag("ru"));
    }

    public List<Restaurant> search(String cuisine, String dish, int minCheck, int maxCheck, Locale locale) {
        Filter filter = new CompositeFilter(new DishFilter(dish, locale), new CuisineFilter(cuisine, locale), new PriceFilter(minCheck, maxCheck));

        List<Restaurant> restaurants = repository.findByFilter(filter);

        log.debug("Поиск ресторанов по фильтрам завершён: найдено {} записей", restaurants.size());

        return restaurants;
    }

    public Restaurant addRestaurant(String name, String address, String cuisine, List<String> dishes, int averageCheck) {
        String cleanName = StringUtilities.trimToNull(name);
        String cleanAddress = StringUtilities.trimToNull(address);
        String cleanCuisine = StringUtilities.trimToNull(cuisine);

        if (cleanName == null || cleanAddress == null || cleanCuisine == null) {
            throw new IllegalArgumentException("error.restaurant.required_fields");
        }
        if (averageCheck <= 0) {
            throw new IllegalArgumentException("error.restaurant.price");
        }
        if (dishes == null || dishes.isEmpty()) {
            throw new IllegalArgumentException("error.restaurant.dishes_required");
        }

        List<String> cleanDishes = new ArrayList<>();
        for (String dish : dishes) {
            String trimmed = StringUtilities.trimToNull(dish);
            if (trimmed != null) {
                cleanDishes.add(trimmed);
            }
        }
        if (cleanDishes.isEmpty()) {
            throw new IllegalArgumentException("error.restaurant.dishes_empty");
        }
        String id = "restaurant_" + UUID.randomUUID().toString().substring(0, 8);
        Restaurant restaurant = new Restaurant(id, cleanName, cleanAddress, cleanCuisine, cleanDishes, averageCheck);
        repository.save(restaurant);

        log.info("Добавлен новый ресторан: id={}", id);

        return restaurant;
    }

    public List<String> getAllCuisines() {
        return repository.getAllCuisines();
    }

    public List<String> getAllCuisines(Locale locale) {
        TreeSet<String> cuisines = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        for (Restaurant restaurant : repository.findAll()) {
            String cuisine = restaurant.getCuisine(locale);

            if (cuisine != null && !cuisine.isBlank()) {
                cuisines.add(cuisine);
            }
        }

        return new ArrayList<>(cuisines);
    }

    public List<String> getAllDishes() {
        return repository.getAllDishes();
    }


    public List<String> getAllDishes(Locale locale) {
        TreeSet<String> dishes = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        for (Restaurant restaurant : repository.findAll()) {
            List<String> restaurantDishes = restaurant.getDishes(locale);

            if (restaurantDishes != null) {
                dishes.addAll(restaurantDishes);
            }
        }

        return new ArrayList<>(dishes);
    }
}
