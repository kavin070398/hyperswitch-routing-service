package com.mobi.routing.domain;

import java.util.List;

/**
 * RoutingRule participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param name name value carried by this routing model
  * @param output output value carried by this routing model
  * @param statements statements value carried by this routing model
 */
public record RoutingRule(
        String name,
        RoutingOutput output,
        List<IfStatement> statements
) {
}
