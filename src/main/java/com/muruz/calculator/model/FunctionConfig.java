package com.muruz.calculator.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FunctionConfig(
        @JsonProperty("function1") String function1,
        @JsonProperty("function2") String function2,
        @JsonProperty("interval") int interval
) {
}
