package com.muruz.calculator.service.formatter;

import com.muruz.calculator.model.CalculationResult;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
public class OrderedFormatter implements OutputFormatter {

    @Override
    public Flux<String> format(Flux<CalculationResult> function1Results,
                               Flux<CalculationResult> function2Results) {

        return Flux.zip(function1Results, function2Results)
                .map(tuple -> formatPair(tuple.getT1(), tuple.getT2()));
    }

    @Override
    public boolean supports(boolean ordered) {
        return ordered;
    }

    private String formatPair(CalculationResult result1, CalculationResult result2) {
        return String.format("%d,%s,%d,%d,%s,%d,%d",
                result1.iteration(),
                result1.result(),
                result1.executionTimeMs(),
                result1.bufferedCount(),
                result2.result(),
                result2.executionTimeMs(),
                result2.bufferedCount()
        );
    }
}
