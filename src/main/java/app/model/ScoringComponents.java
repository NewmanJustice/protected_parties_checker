package app.model;

/**
 * Container for all scoring component scores.
 */
public class ScoringComponents {

    private ComponentScore postcode;
    private ComponentScore numbers;
    private ComponentScore text;

    public ScoringComponents() {
    }

    public ComponentScore getPostcode() {
        return postcode;
    }

    public void setPostcode(ComponentScore postcode) {
        this.postcode = postcode;
    }

    public ComponentScore getNumbers() {
        return numbers;
    }

    public void setNumbers(ComponentScore numbers) {
        this.numbers = numbers;
    }

    public ComponentScore getText() {
        return text;
    }

    public void setText(ComponentScore text) {
        this.text = text;
    }
}
