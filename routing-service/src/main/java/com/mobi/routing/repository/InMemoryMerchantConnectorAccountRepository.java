package com.mobi.routing.repository;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/**
 * InMemoryMerchantConnectorAccountRepository participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Repository
public class InMemoryMerchantConnectorAccountRepository implements MerchantConnectorAccountRepository {
    private final Set<String> activeMcaIds = ConcurrentHashMap.newKeySet();

    /**
     * Executes the InMemoryMerchantConnectorAccountRepository step of the routing service flow.
     *
     */
    public InMemoryMerchantConnectorAccountRepository() {
        activeMcaIds.add("mca_1");
        activeMcaIds.add("mca_2");
        activeMcaIds.add("mca_3");
    }

    /**
     * Executes the findActiveMcaIds step of the routing service flow.
     *
     */
    @Override
    public Set<String> findActiveMcaIds(String merchantId, String profileId) {
        return Set.copyOf(activeMcaIds);
    }
}
