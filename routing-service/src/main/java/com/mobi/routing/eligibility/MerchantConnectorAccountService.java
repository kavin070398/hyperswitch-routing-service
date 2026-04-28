package com.mobi.routing.eligibility;

import com.mobi.routing.repository.MerchantConnectorAccountRepository;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * MerchantConnectorAccountService participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class MerchantConnectorAccountService {
    private final MerchantConnectorAccountRepository repository;

    /**
     * Executes the MerchantConnectorAccountService step of the routing service flow.
     *
     */
    public MerchantConnectorAccountService(MerchantConnectorAccountRepository repository) {
        this.repository = repository;
    }

    /**
     * Executes the activeMcaIds step of the routing service flow.
     *
     */
    public Set<String> activeMcaIds(String merchantId, String profileId) {
        return repository.findActiveMcaIds(merchantId, profileId);
    }
}
