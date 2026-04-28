package com.mobi.routing.fallback;

import com.mobi.routing.domain.ConnectorChoice;
import com.mobi.routing.repository.InMemoryDefaultRoutingConfigRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests fallback append and de-duplication behavior.
 */
class FallbackRoutingServiceTest {
    private final FallbackRoutingService service =
            new FallbackRoutingService(new InMemoryDefaultRoutingConfigRepository());

    /**
     * Verifies fallbacks are appended without duplicating already selected connectors.
     */
    @Test
    void appendFallbacksPreservesOrderAndRemovesDuplicates() {
        ConnectorChoice stripe = new ConnectorChoice("stripe", "mca_1");
        ConnectorChoice adyen = new ConnectorChoice("adyen", "mca_2");

        List<ConnectorChoice> result = service.appendFallbacks(List.of(stripe), List.of(stripe, adyen));

        assertThat(result).containsExactly(stripe, adyen);
    }
}
