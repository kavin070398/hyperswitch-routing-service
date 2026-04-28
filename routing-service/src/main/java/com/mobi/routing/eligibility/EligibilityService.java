package com.mobi.routing.eligibility;

import com.mobi.routing.domain.*;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * EligibilityService participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class EligibilityService {
    private final MerchantConnectorAccountService mcaService;
    private final CapabilityGraphService capabilityGraphService;
    private final boolean requireActiveMca;

    /**
     * Executes the EligibilityService step of the routing service flow.
     *
     */
    public EligibilityService(
            MerchantConnectorAccountService mcaService,
            CapabilityGraphService capabilityGraphService,
            @Value("${routing.eligibility.require-active-mca:true}") boolean requireActiveMca
    ) {
        this.mcaService = mcaService;
        this.capabilityGraphService = capabilityGraphService;
        this.requireActiveMca = requireActiveMca;
    }

    /**
     * Executes the filter step of the routing service flow.
     *
     */
    public List<ConnectorChoice> filter(
            List<ConnectorChoice> candidates,
            String merchantId,
            String profileId,
            TransactionType transactionType,
            RoutingFacts facts,
            List<String> eligibleConnectors
    ) {
        Set<String> activeMcaIds = mcaService.activeMcaIds(merchantId, profileId);
        return candidates.stream()
                .filter(choice -> isRequestEligible(choice, eligibleConnectors))
                .filter(choice -> isMcaActive(choice, activeMcaIds))
                .filter(choice -> capabilityGraphService.isSupported(choice, transactionType, facts))
                .toList();
    }

    private boolean isRequestEligible(ConnectorChoice choice, List<String> eligibleConnectors) {
        return eligibleConnectors == null || eligibleConnectors.isEmpty() || eligibleConnectors.contains(choice.connector());
    }

    private boolean isMcaActive(ConnectorChoice choice, Set<String> activeMcaIds) {
        if (!requireActiveMca) {
            return true;
        }
        return choice.merchantConnectorAccountId() != null && activeMcaIds.contains(choice.merchantConnectorAccountId());
    }
}
