
package bot.wheretoeat.i18n;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public final class Localization {

    private static final String BUNDLE_NAME =
            "bot.wheretoeat.i18n.messages";

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("ru");

    private Localization() {
    }

    // Определяем поддерживаемый язык по языковому коду Telegram
    public static Locale getLocale(String languageCode) {

        if (languageCode == null || languageCode.isBlank()) {
            return DEFAULT_LOCALE;
        }

        Locale telegramLocale =
                Locale.forLanguageTag(languageCode.replace('_', '-'));

        String language = telegramLocale.getLanguage();

        if ("en".equals(language)) {
            return Locale.ENGLISH;
        }

        if ("ru".equals(language)) {
            return Locale.forLanguageTag("ru");
        }

        // Если язык не поддерживается, используем русский
        return DEFAULT_LOCALE;
    }

    // Получаем перевод по ключу
    public static String get(String key, Locale locale) {

        Locale selectedLocale =
                locale == null ? DEFAULT_LOCALE : locale;

        ResourceBundle bundle =
                ResourceBundle.getBundle(BUNDLE_NAME, selectedLocale);

        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            // Если перевод отсутствует, возвращаем сам ключ
            return key;
        }
    }

    // Получаем перевод с подстановкой параметров
    public static String get(
            String key,
            Locale locale,
            Object... arguments
    ) {
        String pattern = get(key, locale);

        return new MessageFormat(
                pattern,
                locale == null ? DEFAULT_LOCALE : locale
        ).format(arguments);
    }
}
