package com.mobi.routing.domain;

/**
 * RoutingOutputType participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public enum RoutingOutputType {
    SINGLE,
    PRIORITY,
    VOLUME_SPLIT,
    VOLUME_SPLIT_PRIORITY
}
