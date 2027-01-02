package io.github.thomasa.refarchcms.backend.setup;

import io.github.thomasa.refarchcms.backend.setup.dto.StarterThemeResponseDTO;
import java.util.List;

public final class StarterThemes {

    public static final String STARTER = "starter";
    public static final String JOURNAL = "journal";

    private StarterThemes() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static List<StarterThemeResponseDTO> bundled() {
        return List.of(
                new StarterThemeResponseDTO(STARTER, "Starter", "A plain mobile-first reader theme."),
                new StarterThemeResponseDTO(JOURNAL, "Journal", "A slightly warmer theme for news and notes."));
    }

    public static boolean isBundled(final String themeId) {
        return STARTER.equals(themeId) || JOURNAL.equals(themeId);
    }
}
