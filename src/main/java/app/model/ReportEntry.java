package app.model;

public class ReportEntry {

    private String timestamp;
    private String user;
    private String action;
    private String inputAddress;
    private Integer matchScore;

    public ReportEntry() {
    }

    public ReportEntry(String timestamp, String user, String action, String inputAddress, Integer matchScore) {
        this.timestamp = timestamp;
        this.user = user;
        this.action = action;
        this.inputAddress = inputAddress;
        this.matchScore = matchScore;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getInputAddress() {
        return inputAddress;
    }

    public void setInputAddress(String inputAddress) {
        this.inputAddress = inputAddress;
    }

    public Integer getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(Integer matchScore) {
        this.matchScore = matchScore;
    }
}
