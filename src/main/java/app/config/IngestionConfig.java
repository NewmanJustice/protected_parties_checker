package app.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Configuration
@ConfigurationProperties(prefix = "ingestion")
public class IngestionConfig {

    private List<DataSource> sources = new ArrayList<>();
    private double minWeight = 0.1;
    private double maxWeight = 10.0;

    public List<DataSource> getSources() {
        return sources;
    }

    public void setSources(List<DataSource> sources) {
        this.sources = sources;
    }

    public double getMinWeight() {
        return minWeight;
    }

    public void setMinWeight(double minWeight) {
        this.minWeight = minWeight;
    }

    public double getMaxWeight() {
        return maxWeight;
    }

    public void setMaxWeight(double maxWeight) {
        this.maxWeight = maxWeight;
    }

    public Optional<DataSource> findByName(String name) {
        return sources.stream()
            .filter(s -> s.getName().equals(name))
            .findFirst();
    }

    public static class DataSource {
        private String name;
        private String path;
        private boolean enabled = true;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
