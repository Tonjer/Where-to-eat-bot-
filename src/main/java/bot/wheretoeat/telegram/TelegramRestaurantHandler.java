package bot.wheretoeat.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import bot.wheretoeat.model.Restaurant;
import bot.wheretoeat.service.RestaurantService;

import java.util.List;

import bot.wheretoeat.service.commands.FindAllRestaurantsCommand;

public class TelegramRestaurantHandler {

    private static final Logger log = LoggerFactory.getLogger(TelegramRestaurantHandler.class);

    private static final int MAX_MESSAGE_LENGTH = 3500;

    private final RestaurantService service;

    public TelegramRestaurantHandler(RestaurantService service) {
        this.service = service;
    }

    public String getAllRestaurantsMessage() {
        List<Restaurant> restaurants = new FindAllRestaurantsCommand(service).execute();
        log.debug("Получен список ресторанов: {} записей", restaurants.size());
        return formatRestaurants(restaurants, "Список заведений");
    }

    // TODO(refactor P2): Использовать одно форматирование карточки здесь и в TelegramBot;
    // заменить обрезание /all и неограниченную отправку /search страницами с доступом к остатку.
    public String formatRestaurants(
            List<Restaurant> restaurants,
            String title
    ) {
        if (restaurants == null || restaurants.isEmpty()) {
            log.debug("Для форматирования получен пустой список ресторанов");
            return "По заданным условиям заведений не найдено.";
        }

        StringBuilder result = new StringBuilder();
        result.append(title).append(":\n\n");

        int count = 0;

        for (Restaurant restaurant : restaurants) {
            String text = (count + 1) + ". "
                    + restaurant.getName() + "\n"
                    + "📍 Адрес: " + restaurant.getAddress() + "\n"
                    + "🌍 Кухня: " + restaurant.getCuisine() + "\n"
                    + "🍽 Блюда: "
                    + String.join(", ", restaurant.getDishes()) + "\n"
                    + "💰 Средний чек: "
                    + restaurant.getAverageCheck() + " ₽\n\n";

            if (result.length() + text.length() > MAX_MESSAGE_LENGTH) {
                result.append(
                        "Список сокращён: не все заведения "
                                + "поместились в одно сообщение."
                );
                break;
            }

            result.append(text);
            count++;
        }

        return result.toString();
    }
}
