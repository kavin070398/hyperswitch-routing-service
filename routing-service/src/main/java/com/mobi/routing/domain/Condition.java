package com.mobi.routing.domain;

import java.util.Map;

/**
 * Condition participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param lhs lhs value carried by this routing model
  * @param operator operator value carried by this routing model
  * @param value value value carried by this routing model
  * @param metadata metadata value carried by this routing model
 */
public record Condition(
        String lhs,
        ComparisonOperator operator,
        Object value,
        Map<String, Object> metadata
) {
}
