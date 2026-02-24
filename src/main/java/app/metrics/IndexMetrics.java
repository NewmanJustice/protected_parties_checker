package app.metrics;

import app.model.IndexState;
import app.service.ProtectedAddressIndex;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class IndexMetrics {

    public IndexMetrics(MeterRegistry registry, ProtectedAddressIndex index) {
        Gauge.builder("protected_parties_index_size", index,
                idx -> idx.getProtectedAddresses().size())
                .description("Number of protected addresses in the index")
                .register(registry);

        Gauge.builder("protected_parties_index_state", index,
                idx -> stateToNumeric(idx.getState()))
                .description("Current state of the protected parties index")
                .register(registry);
    }

    private double stateToNumeric(IndexState state) {
        return switch (state) {
            case INDEX_UNINITIALIZED -> 0;
            case INDEX_LOADING -> 1;
            case INDEX_COMPUTING -> 2;
            case INDEX_READY -> 3;
            case INDEX_DEGRADED -> 4;
        };
    }
}
