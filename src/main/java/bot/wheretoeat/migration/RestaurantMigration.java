package bot.wheretoeat.migration;

import bot.wheretoeat.model.Restaurant;
import bot.wheretoeat.repository.HibernateRestaurantRepository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;

public class RestaurantMigration {

    public static void main(String[] args) {

        ObjectMapper mapper = new ObjectMapper();

        try (InputStream input = RestaurantMigration.class.getClassLoader().getResourceAsStream("restaurant.json")) {

            if (input == null) {
                throw new RuntimeException("restaurant.json не найден");
            }

            List<Restaurant> restaurants = mapper.readValue(input, new TypeReference<List<Restaurant>>() {});

            HibernateRestaurantRepository repository = new HibernateRestaurantRepository();

            for (Restaurant restaurant : restaurants) {

                if (restaurant.getNameEn() == null) {
                    restaurant.setNameEn(restaurant.getNameRu());
                }

                if (restaurant.getAddressEn() == null) {
                    restaurant.setAddressEn(restaurant.getAddressRu());
                }

                if (restaurant.getCuisineEn() == null) {
                    restaurant.setCuisineEn(restaurant.getCuisineRu());
                }

                if (restaurant.getDishesEn() == null
                        || restaurant.getDishesEn().isEmpty()) {
                    restaurant.setDishesEn(restaurant.getDishesRu());
                }

                repository.save(restaurant);
            }

            System.out.println("Перенос ресторанов завершён. Количество: " + restaurants.size());

        } catch (Exception e) {
            throw new RuntimeException("Не удалось перенести рестораны", e);
        }
    }
}