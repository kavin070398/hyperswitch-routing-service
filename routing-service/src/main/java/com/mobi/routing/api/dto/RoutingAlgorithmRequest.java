package com.mobi.routing.api.dto;

import com.mobi.routing.domain.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * RoutingAlgorithmRequest participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param algorithmId algorithmId value carried by this routing model
  * @param merchantId merchantId value carried by this routing model
  * @param profileId profileId value carried by this routing model
  * @param transactionType transactionType value carried by this routing model
  * @param type type value carried by this routing model
  * @param connector connector value carried by this routing model
  * @param connectors connectors value carried by this routing model
  * @param splits splits value carried by this routing model
  * @param rules rules value carried by this routing model
  * @param defaultSelection defaultSelection value carried by this routing model
 */
public record RoutingAlgorithmRequest(
        String algorithmId,
        @NotBlank String merchantId,
        @NotBlank String profileId,
        @NotNull TransactionType transactionType,
        @NotNull AlgorithmType type,
        ConnectorChoice connector,
        List<ConnectorChoice> connectors,
        List<ConnectorVolumeSplit> splits,
        List<RoutingRule> rules,
        RoutingOutput defaultSelection
) {
}
