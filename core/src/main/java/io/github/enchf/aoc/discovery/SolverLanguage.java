package io.github.enchf.aoc.discovery;

import java.util.Locale;

/** Source language of a solver as recorded by its compiler. */
public enum SolverLanguage {
    JAVA("java"), KOTLIN("kt"), SCALA("scala"), GROOVY("groovy"), OTHER("");

    private final String extension;

    SolverLanguage(String extension) {
        this.extension = extension;
    }

    /** Returns the conventional source extension, or an empty string for other languages. */
    public String extension() {
        return extension;
    }

    /** Returns the language name used in CLI output. */
    public String displayName() {
        return name().toLowerCase(Locale.ROOT);
    }

    static SolverLanguage fromSourceFile(String filename) {
        if (filename != null) {
            for (SolverLanguage language : values()) {
                if (language != OTHER && filename.endsWith("." + language.extension)) {
                    return language;
                }
            }
        }
        return OTHER;
    }
}
