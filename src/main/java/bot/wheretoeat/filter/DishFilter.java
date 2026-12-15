package bot.wheretoeat.filter;

import bot.wheretoeat.model.Restaurant;
import bot.wheretoeat.util.StringUtilities;

import java.util.Locale;

public class DishFilter implements Filter {

    private final String dish;
    private final Locale locale;

    public DishFilter(String dish) {
        this(dish, Locale.forLanguageTag("ru"));
    }

    public DishFilter(String dish, Locale locale) {
        this.dish = StringUtilities.trimToNull(dish);
        this.locale = locale == null ? Locale.forLanguageTag("ru") : locale;
    }

    @Override
    public boolean matches(Restaurant restaurant) {
        if (dish == null) {
            return true;
        }

        return restaurant.getDishes(locale).stream()
                .anyMatch(d -> StringUtilities.containsIgnoreCase(d, dish));
    }
}