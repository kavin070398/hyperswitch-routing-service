package com.mobi.routing.domain;

/**
 * DynamicRoutingConfig participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param successRateEnabled successRateEnabled value carried by this routing model
  * @param eliminationEnabled eliminationEnabled value carried by this routing model
  * @param contractEnabled contractEnabled value carried by this routing model
 */
public record DynamicRoutingConfig(
        boolean successRateEnabled,
        boolean eliminationEnabled,
        boolean contractEnabled
) {
}
