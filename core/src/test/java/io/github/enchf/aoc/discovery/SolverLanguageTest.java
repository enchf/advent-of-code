package io.github.enchf.aoc.discovery;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SolverLanguageTest {
    @Test
    void identifiesLanguagesFromSourceFileExtensions() {
        assertEquals(SolverLanguage.JAVA, SolverLanguage.fromSourceFile("Solution.java"));
        assertEquals(SolverLanguage.KOTLIN, SolverLanguage.fromSourceFile("Solution.kt"));
        assertEquals(SolverLanguage.SCALA, SolverLanguage.fromSourceFile("Solution.scala"));
        assertEquals(SolverLanguage.GROOVY, SolverLanguage.fromSourceFile("Solution.groovy"));
    }

    @Test
    void usesOtherForUnknownOrMissingSourceFiles() {
        assertEquals(SolverLanguage.OTHER, SolverLanguage.fromSourceFile("Solution.class"));
        assertEquals(SolverLanguage.OTHER, SolverLanguage.fromSourceFile(null));
        assertEquals("other", SolverLanguage.OTHER.displayName());
        assertEquals("kt", SolverLanguage.KOTLIN.extension());
    }
}
