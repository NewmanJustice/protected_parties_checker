package app.model;

/**
 * Weight configuration for scoring components.
 */
public class ScoringWeights {

    private int postcode;
    private int numbers;
    private int text;

    public ScoringWeights() {
        // Default weights from spec
        this.postcode = 40;
        this.numbers = 20;
        this.text = 40;
    }

    public ScoringWeights(int postcode, int numbers, int text) {
        this.postcode = postcode;
        this.numbers = numbers;
        this.text = text;
    }

    public int getPostcode() {
        return postcode;
    }

    public void setPostcode(int postcode) {
        this.postcode = postcode;
    }

    public int getNumbers() {
        return numbers;
    }

    public void setNumbers(int numbers) {
        this.numbers = numbers;
    }

    public int getText() {
        return text;
    }

    public void setText(int text) {
        this.text = text;
    }
}
