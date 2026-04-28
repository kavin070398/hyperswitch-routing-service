package com.mobi.routing.api.dto;

import com.mobi.routing.domain.ConnectorChoice;
import com.mobi.routing.domain.RoutingFacts;
import com.mobi.routing.domain.TransactionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * RoutingDecisionRequest participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param merchantId merchantId value carried by this routing model
  * @param profileId profileId value carried by this routing model
  * @param transactionType transactionType value carried by this routing model
  * @param facts facts value carried by this routing model
  * @param eligibleConnectors eligibleConnectors value carried by this routing model
  * @param fallbackConnectors fallbackConnectors value carried by this routing model
  * @param requestId requestId value carried by this routing model
 */
public record RoutingDecisionRequest(
        @NotBlank String merchantId,
        @NotBlank String profileId,
        @NotNull TransactionType transactionType,
        @Valid @NotNull RoutingFacts facts,
        List<String> eligibleConnectors,
        List<ConnectorChoice> fallbackConnectors,
        String requestId
) {
}
