package com.mobi.routing.domain;

/**
 * ConnectorScore participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param connectorLabel connectorLabel value carried by this routing model
  * @param score score value carried by this routing model
 */
public record ConnectorScore(String connectorLabel, double score) {
}
