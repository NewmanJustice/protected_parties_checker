package app.model;

public class SystemStatusDto {

    private String ingestionState;
    private int sourcesConfigured;
    private int sourcesLoaded;
    private int totalAddressesIndexed;
    private int totalUniqueTokens;
    private long lastIngestionDurationMs;
    private int errorCount;

    public SystemStatusDto() {
    }

    public String getIngestionState() {
        return ingestionState;
    }

    public void setIngestionState(String ingestionState) {
        this.ingestionState = ingestionState;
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

    public long getLastIngestionDurationMs() {
        return lastIngestionDurationMs;
    }

    public void setLastIngestionDurationMs(long lastIngestionDurationMs) {
        this.lastIngestionDurationMs = lastIngestionDurationMs;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(int errorCount) {
        this.errorCount = errorCount;
    }

    public static SystemStatusDto fromIngestionStatus(IngestionStatus status) {
        SystemStatusDto dto = new SystemStatusDto();
        dto.setIngestionState(status.getState());
        dto.setSourcesConfigured(status.getSourcesConfigured());
        dto.setSourcesLoaded(status.getSourcesLoaded());
        dto.setTotalAddressesIndexed(status.getTotalAddressesIndexed());
        dto.setTotalUniqueTokens(status.getTotalUniqueTokens());
        dto.setLastIngestionDurationMs(status.getIngestionDurationMs());
        dto.setErrorCount(status.getErrorCount());
        return dto;
    }
}
