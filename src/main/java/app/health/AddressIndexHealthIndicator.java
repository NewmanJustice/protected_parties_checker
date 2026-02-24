package app.health;

import app.model.IndexState;
import app.service.ProtectedAddressIndex;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("addressIndex")
public class AddressIndexHealthIndicator implements HealthIndicator {

    private final ProtectedAddressIndex index;

    public AddressIndexHealthIndicator(ProtectedAddressIndex index) {
        this.index = index;
    }

    @Override
    public Health health() {
        IndexState state = index.getState();
        int count = index.getProtectedAddresses().size();

        Health.Builder builder = isReady(state) ? Health.up() : Health.down();

        return builder
                .withDetail("state", state.name())
                .withDetail("addressCount", count)
                .build();
    }

    private boolean isReady(IndexState state) {
        return state == IndexState.INDEX_READY || state == IndexState.INDEX_DEGRADED;
    }
}
