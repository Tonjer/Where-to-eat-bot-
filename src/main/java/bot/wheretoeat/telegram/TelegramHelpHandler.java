
package bot.wheretoeat.telegram;

import bot.wheretoeat.i18n.Localization;

import java.util.Locale;

public class TelegramHelpHandler {

    public String getStartMessage(Locale locale) {
        return Localization.get("welcome", locale)
                + "\n\n"
                + Localization.get("welcome.description", locale)
                + "\n\n"
                + Localization.get("help.hint", locale);
    }

    public String getHelpMessage(Locale locale) {
        return Localization.get("help.title", locale)
                + "\n\n"
                + Localization.get("help.start", locale)
                + "\n"
                + Localization.get("help.help", locale)
                + "\n"
                + Localization.get("help.all", locale)
                + "\n"
                + Localization.get("help.filters", locale)
                + "\n"
                + Localization.get("help.language", locale)
                + "\n\n"
                + Localization.get("help.footer", locale);
    }

    public String getUnknownCommandMessage(Locale locale) {
        return Localization.get("error.unknown", locale)
                + "\n\n"
                + Localization.get("error.unknown.hint", locale)
                + "\n/start"
                + "\n/help"
                + "\n/all"
                + "\n/filters";
    }
}
