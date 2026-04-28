package com.mobi.routing.engine;

import com.mobi.routing.common.RoutingException;
import com.mobi.routing.domain.ConnectorChoice;
import com.mobi.routing.domain.ConnectorVolumeSplit;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * VolumeSplitSelector participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Component
public class VolumeSplitSelector {
    private final SecureRandom random = new SecureRandom();

    /**
     * Executes the selectAndOrder step of the routing service flow.
     *
     */
    public List<ConnectorChoice> selectAndOrder(List<ConnectorVolumeSplit> splits) {
        if (splits == null || splits.isEmpty()) {
            /**
             * Defines the RoutingException contract used by the routing service.
             *
             */
            throw new RoutingException("Volume split routing requires at least one split");
        }

        int total = splits.stream().mapToInt(ConnectorVolumeSplit::split).sum();
        if (total <= 0) {
            /**
             * Defines the RoutingException contract used by the routing service.
             *
             */
            throw new RoutingException("Volume split total weight must be positive");
        }

        int selected = random.nextInt(total);
        int cursor = 0;
        ConnectorVolumeSplit chosen = null;

        for (ConnectorVolumeSplit split : splits) {
            cursor += split.split();
            if (selected < cursor) {
                chosen = split;
                break;
            }
        }

        if (chosen == null) {
            /**
             * Defines the RoutingException contract used by the routing service.
             *
             */
            throw new RoutingException("Unable to select connector from volume split");
        }

        List<ConnectorChoice> ordered = new ArrayList<>();
        ordered.add(chosen.connector());
        for (ConnectorVolumeSplit split : splits) {
            if (!split.connector().equals(chosen.connector())) {
                ordered.add(split.connector());
            }
        }
        return ordered;
    }
}
