package com.mobi.routing.common;

import java.time.Instant;
import java.util.List;

/**
 * ErrorResponse participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param timestamp timestamp value carried by this routing model
  * @param status status value carried by this routing model
  * @param error error value carried by this routing model
  * @param details details value carried by this routing model
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        List<String> details
) {
}
