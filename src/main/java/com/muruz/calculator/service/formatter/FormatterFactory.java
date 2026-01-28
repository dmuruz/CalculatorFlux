package com.muruz.calculator.service.formatter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FormatterFactory {

    private final List<OutputFormatter> formatters;

    public OutputFormatter getFormatter(boolean ordered) {
        return formatters.stream()
                .filter(formatter -> formatter.supports(ordered))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No formatter found for ordered=" + ordered));
    }
}
