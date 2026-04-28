package com.mobi.routing.common;

/**
 * RoutingException participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public class RoutingException extends RuntimeException {
    /**
     * Executes the RoutingException step of the routing service flow.
     *
     */
    public RoutingException(String message) {
        super(message);
    }
}
