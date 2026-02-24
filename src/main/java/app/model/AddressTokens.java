package app.model;

import java.util.List;
import java.util.Objects;

/**
 * Parsed address components: postcode, numbers, and text tokens.
 */
public class AddressTokens {

    private String postcode;
    private List<String> numbers;
    private List<String> text;

    public AddressTokens() {
    }

    public AddressTokens(String postcode, List<String> numbers, List<String> text) {
        this.postcode = postcode;
        this.numbers = numbers;
        this.text = text;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public List<String> getNumbers() {
        return numbers;
    }

    public void setNumbers(List<String> numbers) {
        this.numbers = numbers;
    }

    public List<String> getText() {
        return text;
    }

    public void setText(List<String> text) {
        this.text = text;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AddressTokens that = (AddressTokens) o;
        return Objects.equals(postcode, that.postcode) &&
               Objects.equals(numbers, that.numbers) &&
               Objects.equals(text, that.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(postcode, numbers, text);
    }
}
