package com.mobi.routing.domain;

/**
 * RoutingApproach participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public enum RoutingApproach {
    STRAIGHT_THROUGH_ROUTING,
    PRIORITY_ROUTING,
    VOLUME_BASED_ROUTING,
    RULE_BASED_ROUTING,
    SUCCESS_RATE_EXPLOITATION,
    SUCCESS_RATE_EXPLORATION,
    ELIMINATION_ROUTING,
    CONTRACT_BASED_ROUTING,
    DEFAULT_FALLBACK
}
