package model.expression;

import java.util.Arrays;

/**
 * Functions supported in formulas. Each receives every value gathered from its arguments.
 */
public enum Function {
    SUMA {
        @Override
        double apply(double[] values) {
            return Arrays.stream(values).sum();
        }
    },
    MIN {
        @Override
        double apply(double[] values) {
            return Arrays.stream(values).min().orElseThrow();
        }
    },
    MAX {
        @Override
        double apply(double[] values) {
            return Arrays.stream(values).max().orElseThrow();
        }
    },
    PROMEDIO {
        @Override
        double apply(double[] values) {
            return Arrays.stream(values).average().orElseThrow();
        }
    };

    abstract double apply(double[] values);

    public static Function fromName(String name) {
        try {
            return valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown function: " + name);
        }
    }
}
