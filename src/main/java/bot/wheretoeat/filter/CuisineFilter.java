package bot.wheretoeat.filter;

import bot.wheretoeat.model.Restaurant;
import bot.wheretoeat.util.StringUtilities;

import java.util.Locale;

public class CuisineFilter implements Filter {

    private final String cuisine;
    private final Locale locale;

    public CuisineFilter(String cuisine) {
        this(cuisine, Locale.forLanguageTag("ru"));
    }

    public CuisineFilter(String cuisine, Locale locale) {
        this.cuisine = StringUtilities.trimToNull(cuisine);
        this.locale = locale == null ? Locale.forLanguageTag("ru") : locale;
    }

    @Override
    public boolean matches(Restaurant restaurant) {
        if (cuisine == null) {
            return true;
        }

        return StringUtilities.containsIgnoreCase(restaurant.getCuisine(locale), cuisine);
    }
}