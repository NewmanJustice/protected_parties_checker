package app.model;

/**
 * Explainability output structure for match results.
 */
public class Explanation {

    private String normalized;
    private AddressTokens tokens;
    private ScoringWeights weights;
    private ScoringComponents components;
    private boolean capped;
    private String cappedReason;

    public Explanation() {
        this.weights = new ScoringWeights();
    }

    public String getNormalized() {
        return normalized;
    }

    public void setNormalized(String normalized) {
        this.normalized = normalized;
    }

    public AddressTokens getTokens() {
        return tokens;
    }

    public void setTokens(AddressTokens tokens) {
        this.tokens = tokens;
    }

    public ScoringWeights getWeights() {
        return weights;
    }

    public void setWeights(ScoringWeights weights) {
        this.weights = weights;
    }

    public ScoringComponents getComponents() {
        return components;
    }

    public void setComponents(ScoringComponents components) {
        this.components = components;
    }

    public boolean isCapped() {
        return capped;
    }

    public void setCapped(boolean capped) {
        this.capped = capped;
    }

    public String getCappedReason() {
        return cappedReason;
    }

    public void setCappedReason(String cappedReason) {
        this.cappedReason = cappedReason;
    }
}
