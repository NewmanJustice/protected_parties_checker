package app.model;

public class IngestionStatus {

    private String state;
    private int sourcesConfigured;
    private int sourcesLoaded;
    private int totalAddressesIndexed;
    private int totalUniqueTokens;
    private int errorCount;
    private long ingestionDurationMs;

    public IngestionStatus() {
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public int getSourcesConfigured() {
        return sourcesConfigured;
    }

    public void setSourcesConfigured(int sourcesConfigured) {
        this.sourcesConfigured = sourcesConfigured;
    }

    public int getSourcesLoaded() {
        return sourcesLoaded;
    }

    public void setSourcesLoaded(int sourcesLoaded) {
        this.sourcesLoaded = sourcesLoaded;
    }

    public int getTotalAddressesIndexed() {
        return totalAddressesIndexed;
    }

    public void setTotalAddressesIndexed(int totalAddressesIndexed) {
        this.totalAddressesIndexed = totalAddressesIndexed;
    }

    public int getTotalUniqueTokens() {
        return totalUniqueTokens;
    }

    public void setTotalUniqueTokens(int totalUniqueTokens) {
        this.totalUniqueTokens = totalUniqueTokens;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(int errorCount) {
        this.errorCount = errorCount;
    }

    public long getIngestionDurationMs() {
        return ingestionDurationMs;
    }

    public void setIngestionDurationMs(long ingestionDurationMs) {
        this.ingestionDurationMs = ingestionDurationMs;
    }
}
