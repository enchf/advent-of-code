package io.github.enchf.aoc.cli;

import io.github.enchf.aoc.discovery.SolverLanguage;
import picocli.CommandLine;

import java.util.Locale;

final class SolverLanguageConverter implements CommandLine.ITypeConverter<SolverLanguage> {
    @Override
    public SolverLanguage convert(String value) {
        try {
            return SolverLanguage.valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new CommandLine.TypeConversionException("Unknown solver language: " + value);
        }
    }
}
