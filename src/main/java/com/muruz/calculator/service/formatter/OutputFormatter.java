package com.muruz.calculator.service.formatter;

import com.muruz.calculator.model.CalculationResult;
import reactor.core.publisher.Flux;

public interface OutputFormatter {

    Flux<String> format(Flux<CalculationResult> function1Results,
                        Flux<CalculationResult> function2Results);

    boolean supports(boolean ordered);
}
