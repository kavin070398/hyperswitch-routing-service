package com.mobi.routing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * RoutingServiceApplication participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@EnableCaching
@SpringBootApplication
public class RoutingServiceApplication {
    /**
     * Executes the main step of the routing service flow.
     *
     */
    public static void main(String[] args) {
        SpringApplication.run(RoutingServiceApplication.class, args);
    }
}
