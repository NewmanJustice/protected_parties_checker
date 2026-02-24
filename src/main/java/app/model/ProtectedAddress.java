package app.model;

/**
 * Protected address with original, normalized, and tokenized forms.
 */
public class ProtectedAddress {

    private String id;
    private String type;
    private String rawText;
    private String normalized;
    private AddressTokens tokens;

    public ProtectedAddress() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRawText() {
        return rawText;
    }

    public void setRawText(String rawText) {
        this.rawText = rawText;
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
}
