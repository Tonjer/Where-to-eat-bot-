package bot.wheretoeat.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import bot.wheretoeat.i18n.Localization;
import bot.wheretoeat.model.Restaurant;
import bot.wheretoeat.service.RestaurantService;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TelegramFilterHandler {

    private static final Logger log = LoggerFactory.getLogger(TelegramFilterHandler.class);

    private final RestaurantService service;
    private final TelegramRestaurantHandler restaurantHandler;

    public TelegramFilterHandler(
            RestaurantService service,
            TelegramRestaurantHandler restaurantHandler
    ) {
        this.service = service;
        this.restaurantHandler = restaurantHandler;
    }

    public BotResponse handleCommand(
            UserSession session,
            ParsedCommand command,
            Locale locale
    ) {
        String cmd = command.getCommand();

        log.debug("Обработка команды фильтрации: {}", cmd);

        switch (cmd) {

            case "/filters":
                session.setStep(UserSession.Step.NONE);
                return BotResponse.ofText(getMenu(locale));

            case "/reset":
                session.resetFilters();

                return BotResponse.ofText(
                        Localization.get("filter.reset", locale)
                                + "\n\n"
                                + getMenu(locale)
                );

            case "/cuisine":
                session.setStep(UserSession.Step.FILTER_CUISINE);

                return BotResponse.ofText(getNumberedList(
                        Localization.get("filter.cuisine.choose", locale),
                        service.getAllCuisines(locale),
                        locale
                ));

            case "/dish":
                session.setStep(UserSession.Step.FILTER_DISH);

                return BotResponse.ofText(getNumberedList(
                        Localization.get("filter.dish.choose", locale),
                        service.getAllDishes(locale),
                        locale
                ));

            case "/price":
                session.setStep(UserSession.Step.FILTER_PRICE);

                return BotResponse.ofText(
                        Localization.get("filter.price.choose", locale)
                                + "\n\n"
                                + Localization.get("filter.price.examples", locale)
                                + "\n"
                                + Localization.get("filter.price.up_to", locale)
                                + "\n"
                                + Localization.get("filter.price.from", locale)
                                + "\n"
                                + Localization.get("filter.price.range", locale)
                                + "\n\n"
                                + Localization.get("filter.cancel", locale)
                );

            case "/search":
                session.setStep(UserSession.Step.NONE);
                return search(session, locale);

            default:
                return BotResponse.ofText(
                        Localization.get("filter.unknown", locale)
                                + "\n\n"
                                + Localization.get("filter.unknown.hint", locale)
                );
        }
    }

    public BotResponse handleStepInput(
            UserSession session,
            String rawInput,
            Locale locale
    ) {
        String input = rawInput == null ? "" : rawInput.trim();

        if (input.isEmpty()) {
            return BotResponse.ofText(
                    Localization.get("filter.input.empty", locale)
            );
        }

        if (session.getStep() == UserSession.Step.FILTER_CUISINE) {
            return BotResponse.ofText(selectFromList(
                    session,
                    input,
                    service.getAllCuisines(locale),
                    "cuisine",
                    locale
            ));
        }

        if (session.getStep() == UserSession.Step.FILTER_DISH) {
            return BotResponse.ofText(selectFromList(
                    session,
                    input,
                    service.getAllDishes(locale),
                    "dish",
                    locale
            ));
        }

        if (session.getStep() == UserSession.Step.FILTER_PRICE) {
            return BotResponse.ofText(setPrice(session, input, locale));
        }

        return BotResponse.ofText(
                Localization.get("filter.unknown", locale)
                        + "\n\n"
                        + Localization.get("filter.unknown.hint", locale)
        );
    }

    private String getMenu(Locale locale) {
        return Localization.get("filter.menu.title", locale)
                + "\n\n"
                + Localization.get("filter.menu.description", locale)
                + "\n\n"
                + Localization.get("filter.menu.options", locale)
                + "\n\n"
                + Localization.get("filter.menu.any", locale)
                + "\n\n"
                + Localization.get("filter.menu.result", locale)
                + "\n\n"
                + Localization.get("filter.menu.cuisine", locale)
                + "\n"
                + Localization.get("filter.menu.dish", locale)
                + "\n"
                + Localization.get("filter.menu.price", locale)
                + "\n"
                + Localization.get("filter.menu.search", locale)
                + "\n"
                + Localization.get("filter.menu.reset", locale);
    }

    private String getNumberedList(
            String title,
            List<String> values,
            Locale locale
    ) {
        if (values == null || values.isEmpty()) {
            return Localization.get("filter.list.empty", locale);
        }

        StringBuilder result = new StringBuilder(title).append("\n\n");

        for (int i = 0; i < values.size(); i++) {
            result.append(i + 1)
                    .append(" — ")
                    .append(values.get(i))
                    .append("\n");
        }

        result.append("\n")
                .append(Localization.get("filter.list.cancel", locale));

        return result.toString();
    }

    private String selectFromList(
            UserSession session,
            String input,
            List<String> values,
            String type,
            Locale locale
    ) {
        try {
            int choice = Integer.parseInt(input);

            if (choice < 1 || choice > values.size()) {
                return Localization.get("filter.number.range", locale);
            }

            String selected = values.get(choice - 1);

            if (type.equals("cuisine")) {
                session.setCuisine(selected);
            } else {
                session.setDish(selected);
            }

            session.setStep(UserSession.Step.NONE);

            return Localization.get("filter.selected", locale, selected)
                    + "\n\n"
                    + Localization.get("filter.current", locale)
                    + "\n"
                    + describeFilters(session, locale)
                    + "\n\n"
                    + Localization.get("filter.continue", locale);

        } catch (NumberFormatException e) {
            return Localization.get("filter.number.invalid", locale);
        }
    }

    private String setPrice(
            UserSession session,
            String input,
            Locale locale
    ) {
        String value = input.toLowerCase().replace("₽", "").trim();

        try {
            int min = 0;
            int max = 0;

            String upToPrefix = Localization.get(
                    "filter.price.up_to.prefix",
                    locale
            );

            String fromPrefix = Localization.get(
                    "filter.price.from.prefix",
                    locale
            );

            if (!upToPrefix.isEmpty()
                    && value.startsWith(upToPrefix + " ")) {

                max = Integer.parseInt(
                        value.substring(upToPrefix.length()).trim()
                );

            } else if (!fromPrefix.isEmpty()
                    && value.startsWith(fromPrefix + " ")) {

                min = Integer.parseInt(
                        value.substring(fromPrefix.length()).trim()
                );

            } else {

                String[] parts = value.split("-");

                if (parts.length != 2) {
                    return Localization.get("filter.price.format", locale);
                }

                min = Integer.parseInt(parts[0].trim());
                max = Integer.parseInt(parts[1].trim());
            }

            if (min < 0 || max < 0) {
                return Localization.get("filter.price.negative", locale);
            }

            if (min > 0 && max > 0 && min > max) {
                return Localization.get("filter.price.order", locale);
            }

            session.setMinCheck(min);
            session.setMaxCheck(max);
            session.setStep(UserSession.Step.NONE);

            return Localization.get("filter.price.saved", locale)
                    + "\n\n"
                    + describeFilters(session, locale)
                    + "\n\n"
                    + Localization.get("filter.continue", locale);

        } catch (NumberFormatException e) {
            return Localization.get("filter.price.invalid", locale);
        }
    }

    private BotResponse search(UserSession session, Locale locale) {

        List<Restaurant> found = service.search(
                session.getCuisine(),
                session.getDish(),
                session.getMinCheck(),
                session.getMaxCheck(),
                locale
        );

        session.setLastSearchResults(found);

        log.info("Поиск ресторанов завершён: найдено {} записей", found.size());

        if (found.isEmpty()) {
            return BotResponse.ofText(
                    Localization.get("filter.search.empty", locale)
                            + "\n\n"
                            + Localization.get("filter.search.next", locale)
                            + "\n"
                            + Localization.get("filter.search.back", locale)
            );
        }

        List<BotResponse.OutgoingMessage> messages = new ArrayList<>();

        messages.add(new BotResponse.OutgoingMessage(
                Localization.get("restaurant.search.title", locale)
                        + "\n"
                        + describeFilters(session, locale)
                        + "\n\n"
                        + Localization.get(
                        "restaurant.search.count",
                        locale,
                        found.size()
                )
                        + "\n\n"
                        + Localization.get("restaurant.search.description", locale)
                        + "\n\n"
                        + Localization.get("filter.search.back", locale)
        ));

        for (int i = 0; i < found.size(); i++) {

            Restaurant restaurant = found.get(i);

            String text = (i + 1)
                    + ". " + restaurant.getName(locale) + "\n"
                    + Localization.get("restaurant.address", locale)
                    + ": " + restaurant.getAddress(locale) + "\n"
                    + Localization.get("restaurant.cuisine", locale)
                    + ": " + restaurant.getCuisine(locale) + "\n"
                    + Localization.get("restaurant.dishes", locale)
                    + ": " + String.join(", ", restaurant.getDishes(locale)) + "\n"
                    + Localization.get("restaurant.average_check", locale)
                    + ": " + restaurant.getAverageCheck() + " "
                    + Localization.get("restaurant.currency", locale);

            InlineKeyboardButton reviewButton =
                    new InlineKeyboardButton(
                            Localization.get("restaurant.review.button", locale)
                    );

            reviewButton.setCallbackData(
                    "restaurant_review:" + restaurant.getId()
            );

            InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
            keyboard.setKeyboard(List.of(List.of(reviewButton)));

            messages.add(new BotResponse.OutgoingMessage(text, keyboard));
        }

        return BotResponse.ofMessages(messages);
    }

    private String describeFilters(
            UserSession session,
            Locale locale
    ) {
        String cuisine = session.getCuisine() == null
                ? Localization.get("filter.any", locale)
                : session.getCuisine();

        String dish = session.getDish() == null
                ? Localization.get("filter.any.dish", locale)
                : session.getDish();

        String price;

        if (session.getMinCheck() == 0 && session.getMaxCheck() == 0) {
            price = Localization.get("filter.any.price", locale);
        } else {
            StringBuilder range = new StringBuilder();

            if (session.getMinCheck() > 0) {
                range.append(
                        Localization.get(
                                "filter.price.from.value",
                                locale,
                                session.getMinCheck()
                        )
                );
            } else {
                range.append(
                        Localization.get("filter.no.minimum", locale)
                );
            }

            if (session.getMaxCheck() > 0) {
                range.append(" ")
                        .append(
                                Localization.get(
                                        "filter.price.to.value",
                                        locale,
                                        session.getMaxCheck()
                                )
                        );
            }

            price = range.toString();
        }

        return Localization.get("filter.describe.cuisine", locale)
                + ": " + cuisine
                + "\n"
                + Localization.get("filter.describe.dish", locale)
                + ": " + dish
                + "\n"
                + Localization.get("filter.describe.price", locale)
                + ": " + price;
    }
}
