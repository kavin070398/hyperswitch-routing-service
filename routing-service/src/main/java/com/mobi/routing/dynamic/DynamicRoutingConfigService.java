package com.mobi.routing.dynamic;

import com.mobi.routing.domain.DynamicRoutingConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * DynamicRoutingConfigService participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class DynamicRoutingConfigService {
    private final boolean successRateEnabled;
    private final boolean eliminationEnabled;
    private final boolean contractEnabled;

    /**
     * Executes the DynamicRoutingConfigService step of the routing service flow.
     *
     */
    public DynamicRoutingConfigService(
            @Value("${routing.dynamic.success-rate-enabled:true}") boolean successRateEnabled,
            @Value("${routing.dynamic.elimination-enabled:true}") boolean eliminationEnabled,
            @Value("${routing.dynamic.contract-enabled:true}") boolean contractEnabled
    ) {
        this.successRateEnabled = successRateEnabled;
        this.eliminationEnabled = eliminationEnabled;
        this.contractEnabled = contractEnabled;
    }

    /**
     * Executes the getConfig step of the routing service flow.
     *
     */
    public DynamicRoutingConfig getConfig(String merchantId, String profileId) {
        /**
         * Defines the DynamicRoutingConfig contract used by the routing service.
         *
         */
        return new DynamicRoutingConfig(successRateEnabled, eliminationEnabled, contractEnabled);
    }
}
