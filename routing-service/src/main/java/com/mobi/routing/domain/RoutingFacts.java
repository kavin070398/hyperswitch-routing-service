package com.mobi.routing.domain;

import java.util.Map;

/**
 * RoutingFacts participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param amount amount value carried by this routing model
  * @param currency currency value carried by this routing model
  * @param paymentMethod paymentMethod value carried by this routing model
  * @param paymentMethodType paymentMethodType value carried by this routing model
  * @param cardNetwork cardNetwork value carried by this routing model
  * @param cardBin cardBin value carried by this routing model
  * @param extendedCardBin extendedCardBin value carried by this routing model
  * @param authenticationType authenticationType value carried by this routing model
  * @param captureMethod captureMethod value carried by this routing model
  * @param billingCountry billingCountry value carried by this routing model
  * @param businessCountry businessCountry value carried by this routing model
  * @param businessLabel businessLabel value carried by this routing model
  * @param setupFutureUsage setupFutureUsage value carried by this routing model
  * @param paymentType paymentType value carried by this routing model
  * @param mandateType mandateType value carried by this routing model
  * @param mandateAcceptanceType mandateAcceptanceType value carried by this routing model
  * @param transactionInitiator transactionInitiator value carried by this routing model
  * @param metadata metadata value carried by this routing model
 */
public record RoutingFacts(
        Long amount,
        String currency,
        String paymentMethod,
        String paymentMethodType,
        String cardNetwork,
        String cardBin,
        String extendedCardBin,
        String authenticationType,
        String captureMethod,
        String billingCountry,
        String businessCountry,
        String businessLabel,
        String setupFutureUsage,
        String paymentType,
        String mandateType,
        String mandateAcceptanceType,
        String transactionInitiator,
        Map<String, Object> metadata
) {
    /**
     * Executes the get step of the routing service flow.
     *
     */
    public Object get(String key) {
        return switch (key) {
            case "amount" -> amount;
            case "currency" -> currency;
            case "payment_method" -> paymentMethod;
            case "payment_method_type" -> paymentMethodType;
            case "card_network" -> cardNetwork;
            case "card_bin" -> cardBin;
            case "extended_card_bin" -> extendedCardBin;
            case "authentication_type" -> authenticationType;
            case "capture_method" -> captureMethod;
            case "billing_country" -> billingCountry;
            case "business_country" -> businessCountry;
            case "business_label" -> businessLabel;
            case "setup_future_usage" -> setupFutureUsage;
            case "payment_type" -> paymentType;
            case "mandate_type" -> mandateType;
            case "mandate_acceptance_type" -> mandateAcceptanceType;
            case "transaction_initiator" -> transactionInitiator;
            default -> metadata == null ? null : metadata.get(key);
        };
    }
}
