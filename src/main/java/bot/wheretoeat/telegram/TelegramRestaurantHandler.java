package bot.wheretoeat.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import bot.wheretoeat.i18n.Localization;
import bot.wheretoeat.model.Restaurant;
import bot.wheretoeat.service.RestaurantService;
import bot.wheretoeat.service.commands.FindAllRestaurantsCommand;

import java.util.List;
import java.util.Locale;

public class TelegramRestaurantHandler {

    private static final Logger log = LoggerFactory.getLogger(TelegramRestaurantHandler.class);

    private static final int MAX_MESSAGE_LENGTH = 3500;

    private final RestaurantService service;

    public TelegramRestaurantHandler(RestaurantService service) {
        this.service = service;
    }

    public String getAllRestaurantsMessage(Locale locale) {

        List<Restaurant> restaurants = new FindAllRestaurantsCommand(service).execute();

        log.debug("Получен список ресторанов: {} записей", restaurants.size());

        return formatRestaurants(restaurants, Localization.get("restaurant.list.title", locale), locale);
    }

    public String formatRestaurants(
            List<Restaurant> restaurants,
            String title,
            Locale locale
    ) {
        if (restaurants == null || restaurants.isEmpty()) {

            log.debug("Для форматирования получен пустой список ресторанов");

            return Localization.get("restaurant.empty", locale);
        }

        StringBuilder result = new StringBuilder();
        result.append(title).append(":\n\n");

        int count = 0;

        for (Restaurant restaurant : restaurants) {

            String text = (count + 1) + ". "
                    + restaurant.getName(locale) + "\n"
                    + Localization.get("restaurant.address", locale)
                    + ": " + restaurant.getAddress(locale) + "\n"
                    + Localization.get("restaurant.cuisine", locale)
                    + ": " + restaurant.getCuisine(locale) + "\n"
                    + Localization.get("restaurant.dishes", locale)
                    + ": " + String.join(", ", restaurant.getDishes(locale)) + "\n"
                    + Localization.get("restaurant.average_check", locale)
                    + ": " + restaurant.getAverageCheck() + " "
                    + Localization.get("restaurant.currency", locale)
                    + "\n\n";

            if (result.length() + text.length() > MAX_MESSAGE_LENGTH) {
                result.append(
                        Localization.get("restaurant.list.limited", locale)
                );
                break;
            }

            result.append(text);
            count++;
        }

        return result.toString();
    }
}
