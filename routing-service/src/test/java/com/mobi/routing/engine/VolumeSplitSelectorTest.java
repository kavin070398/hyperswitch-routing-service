package com.mobi.routing.engine;

import com.mobi.routing.domain.ConnectorChoice;
import com.mobi.routing.domain.ConnectorVolumeSplit;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests parity behavior for volume split routing.
 */
class VolumeSplitSelectorTest {
    private final VolumeSplitSelector selector = new VolumeSplitSelector();

    /**
     * Verifies that volume split returns a full ordered connector list instead of only the selected connector.
     */
    @Test
    void selectAndOrderReturnsAllConnectorsWithChosenFirst() {
        ConnectorChoice first = new ConnectorChoice("stripe", "mca_1");
        ConnectorChoice second = new ConnectorChoice("adyen", "mca_2");

        List<ConnectorChoice> ordered = selector.selectAndOrder(List.of(
                new ConnectorVolumeSplit(100, first),
                new ConnectorVolumeSplit(0, second)
        ));

        assertThat(ordered).containsExactly(first, second);
    }
}
