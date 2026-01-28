package com.muruz.calculator.service.formatter;

import com.muruz.calculator.model.CalculationResult;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
public class UnorderedFormatter implements OutputFormatter {

    @Override
    public Flux<String> format(Flux<CalculationResult> function1Results,
                               Flux<CalculationResult> function2Results) {

        return Flux.merge(
                function1Results.map(this::formatResult),
                function2Results.map(this::formatResult)
        );
    }

    @Override
    public boolean supports(boolean ordered) {
        return !ordered;
    }

    private String formatResult(CalculationResult result) {
        return String.format("%d,%d,%s,%d",
                result.iteration(),
                result.functionNumber(),
                result.result(),
                result.executionTimeMs()
        );
    }
}
