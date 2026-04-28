package com.mobi.routing.domain;

/**
 * AlgorithmType participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public enum AlgorithmType {
    SINGLE,
    PRIORITY,
    VOLUME_SPLIT,
    RULE_BASED
}
