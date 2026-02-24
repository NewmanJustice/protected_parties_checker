package app.service;

import app.config.IngestionConfig;
import app.model.AddressTokens;
import app.model.IndexState;
import app.model.IngestionStatus;
import app.model.ProtectedAddress;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
public class ProtectedAddressIndex {

    private static final Logger logger = LoggerFactory.getLogger(ProtectedAddressIndex.class);

    private final AddressNormalizer normalizer;
    private final ScoringEngine scoringEngine;
    private final ObjectMapper objectMapper;
    private final IngestionConfig config;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    private List<ProtectedAddress> protectedAddresses;
    private Map<String, Double> idfWeights;
    private volatile IndexState state = IndexState.INDEX_UNINITIALIZED;
    private int sourcesLoaded;
    private int errorCount;
    private long ingestionDurationMs;

    @Autowired
    public ProtectedAddressIndex(AddressNormalizer normalizer,
                                  ScoringEngine scoringEngine,
                                  IngestionConfig config) {
        this.normalizer = normalizer;
        this.scoringEngine = scoringEngine;
        this.config = config;
        this.objectMapper = new ObjectMapper();
        this.protectedAddresses = new ArrayList<>();
        this.idfWeights = new HashMap<>();
    }

    @PostConstruct
    public void init() {
        reload();
    }

    public IngestionStatus reload() {
        lock.writeLock().lock();
        try {
            long startTime = System.currentTimeMillis();
            state = IndexState.INDEX_LOADING;
            protectedAddresses = new ArrayList<>();
            idfWeights = new HashMap<>();
            sourcesLoaded = 0;
            errorCount = 0;

            logger.info("Starting data ingestion...");
            loadProtectedAddresses();

            state = IndexState.INDEX_COMPUTING;
            logger.info("Computing IDF weights...");
            computeIdfWeights();
            scoringEngine.setIdfWeights(idfWeights);

            ingestionDurationMs = System.currentTimeMillis() - startTime;

            if (protectedAddresses.isEmpty()) {
                state = IndexState.INDEX_DEGRADED;
                logger.warn("Ingestion complete but no addresses loaded - index in degraded state");
            } else {
                state = IndexState.INDEX_READY;
                logger.info("Ingestion complete: {} addresses indexed, {} unique tokens, {} ms",
                    protectedAddresses.size(), idfWeights.size(), ingestionDurationMs);
            }

            return getStatus();
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void loadProtectedAddresses() {
        List<IngestionConfig.DataSource> sources = config.getSources();

        if (sources.isEmpty()) {
            logger.warn("No data sources configured, using fallback data");
            loadFallbackData();
            return;
        }

        for (IngestionConfig.DataSource source : sources) {
            if (!source.isEnabled()) {
                logger.info("Skipping disabled source: {}", source.getName());
                continue;
            }

            try {
                List<ProtectedAddress> addresses = loadFromFile(source.getPath());
                if (!addresses.isEmpty()) {
                    protectedAddresses.addAll(addresses);
                    sourcesLoaded++;
                    logger.info("Loaded {} addresses from {}", addresses.size(), source.getName());
                }
            } catch (Exception e) {
                logger.warn("Could not load {}: {}", source.getName(), e.getMessage());
            }
        }

        if (protectedAddresses.isEmpty()) {
            logger.warn("No addresses loaded from configured sources, using fallback data");
            loadFallbackData();
        }
    }

    private List<ProtectedAddress> loadFromFile(String filename) throws IOException {
        List<ProtectedAddress> result = new ArrayList<>();

        InputStream inputStream = null;
        try {
            Resource resource = new ClassPathResource(filename);
            if (resource.exists()) {
                inputStream = resource.getInputStream();
            }
        } catch (Exception e) {
            // Ignore, try file system
        }

        if (inputStream == null) {
            File file = new File("data/" + filename);
            if (file.exists()) {
                inputStream = new java.io.FileInputStream(file);
            }
        }

        if (inputStream == null) {
            return result;
        }

        List<JsonNode> rawEntries = objectMapper.readValue(inputStream, new TypeReference<List<JsonNode>>() {});

        for (JsonNode entry : rawEntries) {
            try {
                ProtectedAddress pa = parseEntry(entry);
                if (pa != null) {
                    result.add(pa);
                }
            } catch (Exception e) {
                errorCount++;
                String entryId = entry.has("id") ? entry.get("id").asText() : "unknown";
                logger.warn("Skipping malformed entry {}: {}", entryId, e.getMessage());
            }
        }

        return result;
    }

    private ProtectedAddress parseEntry(JsonNode entry) {
        ProtectedAddress pa = new ProtectedAddress();
        pa.setId(entry.has("id") ? entry.get("id").asText() : "");
        pa.setType(entry.has("type") ? entry.get("type").asText() : "");
        pa.setRawText(entry.has("rawText") ? entry.get("rawText").asText() : "");

        String normalized = normalizer.normalize(pa.getRawText());
        pa.setNormalized(normalized);

        if (entry.has("canonical") && entry.get("canonical").isObject()) {
            pa.setTokens(parseCanonicalTokens(entry.get("canonical"), pa.getType()));
            logger.debug("Using pre-computed canonical data for entry {}", pa.getId());
        } else if (entry.has("tokens") && entry.get("tokens").isObject()) {
            pa.setTokens(parseTokensNode(entry.get("tokens")));
            logger.debug("Using pre-computed tokens for entry {}", pa.getId());
        } else {
            pa.setTokens(normalizer.tokenize(normalized));
        }

        return pa;
    }

    private AddressTokens parseCanonicalTokens(JsonNode canonical, String type) {
        AddressTokens tokens = new AddressTokens();

        String postcodeOutward = canonical.has("postcodeOutward") ? canonical.get("postcodeOutward").asText().toUpperCase() : "";
        String postcodeInward = canonical.has("postcodeInward") ? canonical.get("postcodeInward").asText().toUpperCase() : "";
        if (!postcodeInward.isEmpty() && !postcodeOutward.isEmpty()) {
            tokens.setPostcode(postcodeOutward + " " + postcodeInward);
        } else {
            tokens.setPostcode("");
        }

        List<String> numbers = new ArrayList<>();
        if (canonical.has("numbers") && canonical.get("numbers").isArray()) {
            for (JsonNode n : canonical.get("numbers")) {
                numbers.add(n.asText());
            }
        }
        tokens.setNumbers(numbers);

        Set<String> postcodeParts = new HashSet<>();
        if (!postcodeOutward.isEmpty()) postcodeParts.add(postcodeOutward);
        if (!postcodeInward.isEmpty()) postcodeParts.add(postcodeInward);

        List<String> text = new ArrayList<>();
        if (canonical.has("tokens") && canonical.get("tokens").isArray()) {
            for (JsonNode t : canonical.get("tokens")) {
                String token = t.asText().toUpperCase();
                if (!token.matches("\\d+") && token.length() > 1 && !postcodeParts.contains(token)) {
                    text.add(token);
                }
            }
        }
        tokens.setText(text);

        return tokens;
    }

    private AddressTokens parseTokensNode(JsonNode tokensNode) {
        AddressTokens tokens = new AddressTokens();
        tokens.setPostcode(tokensNode.has("postcode") ? tokensNode.get("postcode").asText() : "");

        List<String> numbers = new ArrayList<>();
        if (tokensNode.has("numbers") && tokensNode.get("numbers").isArray()) {
            for (JsonNode n : tokensNode.get("numbers")) {
                numbers.add(n.asText());
            }
        }
        tokens.setNumbers(numbers);

        List<String> text = new ArrayList<>();
        if (tokensNode.has("text") && tokensNode.get("text").isArray()) {
            for (JsonNode t : tokensNode.get("text")) {
                text.add(t.asText());
            }
        }
        tokens.setText(text);

        return tokens;
    }

    private void loadFallbackData() {
        String[][] testData = {
            {"crown-001", "crown", "10 Downing Street London SW1A 2AA"},
            {"embassy-001", "embassy", "Embassy of France 58 Knightsbridge London SW1X 7JT"},
            {"public-001", "public", "221B Baker Street London NW1 6XE"},
            {"crown-002", "crown", "Flat 5 10 Downing Street London SW1A 2AA"}
        };

        for (String[] data : testData) {
            ProtectedAddress pa = new ProtectedAddress();
            pa.setId(data[0]);
            pa.setType(data[1]);
            pa.setRawText(data[2]);
            String normalized = normalizer.normalize(data[2]);
            pa.setNormalized(normalized);
            pa.setTokens(normalizer.tokenize(normalized));
            protectedAddresses.add(pa);
        }
        sourcesLoaded = 1;
    }

    private void computeIdfWeights() {
        Map<String, Integer> documentFrequency = new HashMap<>();
        int totalDocuments = protectedAddresses.size();

        for (ProtectedAddress pa : protectedAddresses) {
            if (pa.getTokens() == null || pa.getTokens().getText() == null) {
                continue;
            }
            Set<String> uniqueTokens = new HashSet<>(pa.getTokens().getText());
            for (String token : uniqueTokens) {
                documentFrequency.merge(token, 1, Integer::sum);
            }
        }

        for (Map.Entry<String, Integer> entry : documentFrequency.entrySet()) {
            String token = entry.getKey();
            int df = entry.getValue();
            double idf = Math.log((double)(totalDocuments + 1) / (df + 1)) + 1;

            idf = applyDomainMultiplier(token, idf);
            idf = clampWeight(idf);

            idfWeights.put(token, idf);
        }

        logIdfSummary();
    }

    private double applyDomainMultiplier(String token, double idf) {
        Set<String> genericTerms = Set.of(
            "STREET", "ROAD", "AVENUE", "DRIVE", "LANE", "COURT", "PLACE",
            "HOUSE", "BUILDING", "FLAT", "UNIT", "THE"
        );

        Set<String> highSignalTerms = Set.of(
            "EMBASSY", "PALACE", "CASTLE", "PARLIAMENT", "CROWN",
            "COMMISSION", "HIGH", "ROYAL", "DOWNING", "BUCKINGHAM"
        );

        if (genericTerms.contains(token)) {
            return idf * 0.5;
        } else if (highSignalTerms.contains(token)) {
            return idf * 2.0;
        }

        return idf;
    }

    private double clampWeight(double weight) {
        return Math.max(config.getMinWeight(), Math.min(config.getMaxWeight(), weight));
    }

    private void logIdfSummary() {
        if (idfWeights.isEmpty()) {
            logger.info("No IDF weights computed (empty corpus)");
            return;
        }

        double min = idfWeights.values().stream().min(Double::compareTo).orElse(0.0);
        double max = idfWeights.values().stream().max(Double::compareTo).orElse(0.0);

        logger.info("IDF summary: {} unique tokens, weight range [{}, {}]",
            idfWeights.size(), String.format("%.3f", min), String.format("%.3f", max));
    }

    public IndexState getState() {
        return state;
    }

    public boolean isReady() {
        return state == IndexState.INDEX_READY || state == IndexState.INDEX_DEGRADED;
    }

    public boolean isDegraded() {
        return state == IndexState.INDEX_DEGRADED;
    }

    public IngestionStatus getStatus() {
        lock.readLock().lock();
        try {
            IngestionStatus status = new IngestionStatus();
            status.setState(state.name());
            status.setSourcesConfigured(config.getSources().size());
            status.setSourcesLoaded(sourcesLoaded);
            status.setTotalAddressesIndexed(protectedAddresses.size());
            status.setTotalUniqueTokens(idfWeights.size());
            status.setErrorCount(errorCount);
            status.setIngestionDurationMs(ingestionDurationMs);
            return status;
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<ProtectedAddress> getProtectedAddresses() {
        lock.readLock().lock();
        try {
            return Collections.unmodifiableList(protectedAddresses);
        } finally {
            lock.readLock().unlock();
        }
    }

    public Map<String, Double> getIdfWeights() {
        lock.readLock().lock();
        try {
            return Collections.unmodifiableMap(idfWeights);
        } finally {
            lock.readLock().unlock();
        }
    }

    public double getMinWeight() {
        return config.getMinWeight();
    }

    public double getMaxWeight() {
        return config.getMaxWeight();
    }
}
