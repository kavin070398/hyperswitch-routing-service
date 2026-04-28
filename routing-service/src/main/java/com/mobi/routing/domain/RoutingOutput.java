package com.mobi.routing.domain;

import java.util.List;

/**
 * RoutingOutput participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param type type value carried by this routing model
  * @param connector connector value carried by this routing model
  * @param connectors connectors value carried by this routing model
  * @param splits splits value carried by this routing model
 */
public record RoutingOutput(
        RoutingOutputType type,
        ConnectorChoice connector,
        List<ConnectorChoice> connectors,
        List<ConnectorVolumeSplit> splits
) {
}
