package com.muruz.calculator.service.executor;

import lombok.extern.slf4j.Slf4j;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;
import org.graalvm.polyglot.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PythonExecutor implements FunctionExecutor {

    @Override
    public double execute(String functionCode, int parameter) throws Exception {
        try {
            String jsCode = convertSimplePythonToJs(functionCode);

            try (Context context = Context.newBuilder("js")
                    .allowAllAccess(false)
                    .build()) {

                String script = String.format("(%s)(%d)", jsCode, parameter);
                Value result = context.eval("js", script);

                if (result.isNumber()) {
                    return result.asDouble();
                } else {
                    throw new IllegalArgumentException("Function must return a number");
                }
            }
        } catch (PolyglotException e) {
            log.error("Python execution error: {}", e.getMessage());
            throw new Exception(e.getMessage(), e);
        }
    }

    @Override
    public boolean supports(String functionCode) {
        return functionCode != null &&
                (functionCode.trim().startsWith("lambda") || functionCode.trim().startsWith("def"));
    }

    private String convertSimplePythonToJs(String pythonCode) {
        if (pythonCode.trim().startsWith("lambda")) {
            String body = pythonCode.substring(pythonCode.indexOf(":") + 1).trim();
            return String.format("function(x) { return %s; }", body);
        }
        return pythonCode;
    }
}
