package app.model;

/**
 * Request DTO with address field for the match API.
 */
public class MatchRequest {

    private String address;

    public MatchRequest() {
    }

    public MatchRequest(String address) {
        this.address = address;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
