package com.mobi.routing.engine;

import com.mobi.routing.domain.*;
import java.math.BigDecimal;
import java.util.Collection;
import org.springframework.stereotype.Component;

/**
 * ConditionEvaluator participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Component
public class ConditionEvaluator {
    /**
     * Executes the matches step of the routing service flow.
     *
     */
    public boolean matches(Condition condition, RoutingFacts facts) {
        Object actual = facts.get(condition.lhs());
        Object expected = condition.value();

        return switch (condition.operator()) {
            case EXISTS -> actual != null;
            case NOT_EXISTS -> actual == null;
            case EQUALS -> actual != null && normalize(actual).equals(normalize(expected));
            case NOT_EQUALS -> actual == null || !normalize(actual).equals(normalize(expected));
            case IN -> contains(expected, actual);
            case NOT_IN -> !contains(expected, actual);
            case GREATER_THAN -> compare(actual, expected) > 0;
            case GREATER_THAN_OR_EQUALS -> compare(actual, expected) >= 0;
            case LESS_THAN -> compare(actual, expected) < 0;
            case LESS_THAN_OR_EQUALS -> compare(actual, expected) <= 0;
        };
    }

    private Object normalize(Object value) {
        return value instanceof String str ? str.trim().toLowerCase() : value;
    }

    private boolean contains(Object expectedCollection, Object actual) {
        if (expectedCollection instanceof Collection<?> collection) {
            return collection.stream().map(this::normalize).anyMatch(item -> item.equals(normalize(actual)));
        }
        return false;
    }

    private int compare(Object actual, Object expected) {
        if (actual == null || expected == null) {
            return -1;
        }
        BigDecimal left = new BigDecimal(actual.toString());
        BigDecimal right = new BigDecimal(expected.toString());
        return left.compareTo(right);
    }
}
