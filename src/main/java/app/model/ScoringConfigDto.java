package app.model;

public class ScoringConfigDto {

    private Integer postcodeWeight;
    private Integer numbersWeight;
    private Integer textWeight;
    private Integer postcodeMismatchCap;
    private Integer numberMismatchCap;

    public ScoringConfigDto() {
    }

    public ScoringConfigDto(int postcodeWeight, int numbersWeight, int textWeight,
                            int postcodeMismatchCap, int numberMismatchCap) {
        this.postcodeWeight = postcodeWeight;
        this.numbersWeight = numbersWeight;
        this.textWeight = textWeight;
        this.postcodeMismatchCap = postcodeMismatchCap;
        this.numberMismatchCap = numberMismatchCap;
    }

    public Integer getPostcodeWeight() {
        return postcodeWeight;
    }

    public void setPostcodeWeight(Integer postcodeWeight) {
        this.postcodeWeight = postcodeWeight;
    }

    public Integer getNumbersWeight() {
        return numbersWeight;
    }

    public void setNumbersWeight(Integer numbersWeight) {
        this.numbersWeight = numbersWeight;
    }

    public Integer getTextWeight() {
        return textWeight;
    }

    public void setTextWeight(Integer textWeight) {
        this.textWeight = textWeight;
    }

    public Integer getPostcodeMismatchCap() {
        return postcodeMismatchCap;
    }

    public void setPostcodeMismatchCap(Integer postcodeMismatchCap) {
        this.postcodeMismatchCap = postcodeMismatchCap;
    }

    public Integer getNumberMismatchCap() {
        return numberMismatchCap;
    }

    public void setNumberMismatchCap(Integer numberMismatchCap) {
        this.numberMismatchCap = numberMismatchCap;
    }

    public boolean hasAllFields() {
        return postcodeWeight != null && numbersWeight != null && textWeight != null
            && postcodeMismatchCap != null && numberMismatchCap != null;
    }

    public boolean weightsSum100() {
        if (!hasAllFields()) return false;
        return postcodeWeight + numbersWeight + textWeight == 100;
    }

    public boolean capsInRange() {
        if (!hasAllFields()) return false;
        return postcodeMismatchCap >= 0 && postcodeMismatchCap <= 100
            && numberMismatchCap >= 0 && numberMismatchCap <= 100;
    }
}
