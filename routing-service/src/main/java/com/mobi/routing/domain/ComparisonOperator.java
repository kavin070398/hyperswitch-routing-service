package com.mobi.routing.domain;

/**
 * ComparisonOperator participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public enum ComparisonOperator {
    EQUALS,
    NOT_EQUALS,
    GREATER_THAN,
    GREATER_THAN_OR_EQUALS,
    LESS_THAN,
    LESS_THAN_OR_EQUALS,
    IN,
    NOT_IN,
    EXISTS,
    NOT_EXISTS
}
