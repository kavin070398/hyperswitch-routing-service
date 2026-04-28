package com.mobi.routing.api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * RoutingScoreUpdateRequest participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param merchantId merchantId value carried by this routing model
  * @param profileId profileId value carried by this routing model
  * @param paymentId paymentId value carried by this routing model
  * @param connector connector value carried by this routing model
  * @param merchantConnectorAccountId merchantConnectorAccountId value carried by this routing model
  * @param status status value carried by this routing model
 */
public record RoutingScoreUpdateRequest(
        @NotBlank String merchantId,
        @NotBlank String profileId,
        @NotBlank String paymentId,
        @NotBlank String connector,
        String merchantConnectorAccountId,
        @NotBlank String status
) {
    /**
     * Executes the connectorLabel step of the routing service flow.
     *
     */
    public String connectorLabel() {
        return merchantConnectorAccountId == null || merchantConnectorAccountId.isBlank()
                ? connector
                : connector + ":" + merchantConnectorAccountId;
    }
}
