package com.mobi.routing.domain;

/**
 * TransactionType participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public enum TransactionType {
    PAYMENT,
    PAYOUT,
    THREE_DS_AUTHENTICATION
}
