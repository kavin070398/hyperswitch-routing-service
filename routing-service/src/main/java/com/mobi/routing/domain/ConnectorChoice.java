package com.mobi.routing.domain;

/**
 * ConnectorChoice participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param connector connector value carried by this routing model
  * @param merchantConnectorAccountId merchantConnectorAccountId value carried by this routing model
 */
public record ConnectorChoice(String connector, String merchantConnectorAccountId) {
    /**
     * Executes the label step of the routing service flow.
     *
     */
    public String label() {
        return merchantConnectorAccountId == null || merchantConnectorAccountId.isBlank()
                ? connector
                : connector + ":" + merchantConnectorAccountId;
    }
}
