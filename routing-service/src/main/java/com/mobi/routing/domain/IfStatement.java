package com.mobi.routing.domain;

import java.util.List;

/**
 * IfStatement participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param conditions conditions value carried by this routing model
  * @param nested nested value carried by this routing model
 */
public record IfStatement(
        List<Condition> conditions,
        List<IfStatement> nested
) {
}
