package com.mobi.routing.repository;

import com.mobi.routing.domain.ConnectorChoice;
import com.mobi.routing.domain.TransactionType;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/**
 * InMemoryDefaultRoutingConfigRepository participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Repository
public class InMemoryDefaultRoutingConfigRepository implements DefaultRoutingConfigRepository {
    private final Map<String, List<ConnectorChoice>> defaults = new ConcurrentHashMap<>();

    /**
     * Executes the findDefaultFallbacks step of the routing service flow.
     *
     */
    @Override
    public List<ConnectorChoice> findDefaultFallbacks(String profileId, TransactionType transactionType) {
        return defaults.getOrDefault(key(profileId, transactionType), List.of());
    }

    /**
     * Executes the saveDefaultFallbacks step of the routing service flow.
     *
     */
    @Override
    public List<ConnectorChoice> saveDefaultFallbacks(String profileId, TransactionType transactionType, List<ConnectorChoice> connectors) {
        defaults.put(key(profileId, transactionType), List.copyOf(connectors));
        return connectors;
    }

    private String key(String profileId, TransactionType transactionType) {
        return profileId + "|" + transactionType;
    }
}
