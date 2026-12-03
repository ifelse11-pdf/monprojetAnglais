package com.darijadiali.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.function.Predicate;

public final class SlugUtil {

    private SlugUtil() {
    }

    public static String slugify(String text) {
        String base = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return base.isEmpty() ? "lecon" : base;
    }

    /** Retourne un slug qui n'existe pas encore (ajoute -2, -3, ... si besoin). */
    public static String uniqueSlug(String text, Predicate<String> exists) {
        String base = slugify(text);
        String candidate = base;
        int counter = 2;
        while (exists.test(candidate)) {
            candidate = base + "-" + counter++;
        }
        return candidate;
    }

    /** Minuscules sans accents, pour les recherches. */
    public static String fold(String text) {
        if (text == null) {
            return "";
        }
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
