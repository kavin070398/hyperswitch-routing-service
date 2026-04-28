package com.mobi.routing.repository;

import java.util.Set;

/**
 * MerchantConnectorAccountRepository participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public interface MerchantConnectorAccountRepository {
    /**
     * Defines the findActiveMcaIds contract used by the routing service.
     *
     */
    Set<String> findActiveMcaIds(String merchantId, String profileId);
}
