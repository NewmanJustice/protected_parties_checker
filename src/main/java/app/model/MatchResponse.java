package app.model;

/**
 * Response DTO with score and explanation.
 */
public class MatchResponse {

    private int score;
    private Explanation explain;

    public MatchResponse() {
    }

    public MatchResponse(int score, Explanation explain) {
        this.score = score;
        this.explain = explain;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public Explanation getExplain() {
        return explain;
    }

    public void setExplain(Explanation explain) {
        this.explain = explain;
    }
}
