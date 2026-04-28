package com.mobi.routing.domain;

/**
 * ConnectorVolumeSplit participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param split split value carried by this routing model
  * @param connector connector value carried by this routing model
 */
public record ConnectorVolumeSplit(int split, ConnectorChoice connector) {
}
