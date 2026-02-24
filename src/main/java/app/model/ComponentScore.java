package app.model;

import java.util.List;

/**
 * Score details for a single component (postcode, numbers, or text).
 */
public class ComponentScore {

    private Object input;
    private Object candidate;
    private double score;

    public ComponentScore() {
    }

    public ComponentScore(Object input, Object candidate, double score) {
        this.input = input;
        this.candidate = candidate;
        this.score = score;
    }

    public Object getInput() {
        return input;
    }

    public void setInput(Object input) {
        this.input = input;
    }

    public Object getCandidate() {
        return candidate;
    }

    public void setCandidate(Object candidate) {
        this.candidate = candidate;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}
