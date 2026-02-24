package app.service;

import app.model.*;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Scoring engine implementing weighted Jaccard similarity with capping.
 * Ported from JavaScript implementation.
 */
@Service
public class ScoringEngine {

    private int postcodeWeight = 40;
    private int numbersWeight = 20;
    private int textWeight = 40;
    private int postcodeMismatchCap = 50;
    private int numberMismatchCap = 80;

    private Map<String, Double> idfWeights;

    public ScoringEngine() {
        // Default IDF weights (will be updated by ProtectedAddressIndex)
        this.idfWeights = new HashMap<>();
        idfWeights.put("DOWNING", 2.0);
        idfWeights.put("BAKER", 2.0);
        idfWeights.put("STREET", 1.0);
        idfWeights.put("FLAT", 1.0);
        idfWeights.put("LONDON", 1.0);
        idfWeights.put("BUCKINGHAM", 2.5);
        idfWeights.put("PALACE", 2.0);
        idfWeights.put("EMBASSY", 2.5);
        idfWeights.put("WESTMINSTER", 1.5);
    }

    /**
     * Set IDF weights from index computation.
     */
    public void setIdfWeights(Map<String, Double> weights) {
        this.idfWeights = weights;
    }

    public int getPostcodeWeight() {
        return postcodeWeight;
    }

    public void setPostcodeWeight(int postcodeWeight) {
        this.postcodeWeight = postcodeWeight;
    }

    public int getNumbersWeight() {
        return numbersWeight;
    }

    public void setNumbersWeight(int numbersWeight) {
        this.numbersWeight = numbersWeight;
    }

    public int getTextWeight() {
        return textWeight;
    }

    public void setTextWeight(int textWeight) {
        this.textWeight = textWeight;
    }

    public int getPostcodeMismatchCap() {
        return postcodeMismatchCap;
    }

    public void setPostcodeMismatchCap(int postcodeMismatchCap) {
        this.postcodeMismatchCap = postcodeMismatchCap;
    }

    public int getNumberMismatchCap() {
        return numberMismatchCap;
    }

    public void setNumberMismatchCap(int numberMismatchCap) {
        this.numberMismatchCap = numberMismatchCap;
    }

    public ScoringResult computeScore(AddressTokens inputTokens, AddressTokens candidateTokens) {
        ScoringComponents components = new ScoringComponents();
        ScoringWeights weights = new ScoringWeights(postcodeWeight, numbersWeight, textWeight);

        // Postcode scoring (binary: match or not)
        double postcodeScore = scorePostcode(inputTokens.getPostcode(), candidateTokens.getPostcode());
        components.setPostcode(new ComponentScore(
            inputTokens.getPostcode(),
            candidateTokens.getPostcode(),
            postcodeScore
        ));

        // Numbers scoring (any match counts)
        double numbersScore = scoreNumbers(inputTokens.getNumbers(), candidateTokens.getNumbers());
        components.setNumbers(new ComponentScore(
            inputTokens.getNumbers(),
            candidateTokens.getNumbers(),
            numbersScore
        ));

        // Text scoring (Weighted Jaccard)
        double textScore = scoreText(inputTokens.getText(), candidateTokens.getText());
        components.setText(new ComponentScore(
            inputTokens.getText(),
            candidateTokens.getText(),
            textScore
        ));

        double rawScore = postcodeScore * postcodeWeight
                        + numbersScore * numbersWeight
                        + textScore * textWeight;

        boolean capped = false;
        String cappedReason = "";

        if (postcodeScore == 0 && inputTokens.getPostcode() != null && !inputTokens.getPostcode().isEmpty()) {
            rawScore = Math.min(rawScore, postcodeMismatchCap);
            capped = true;
            cappedReason = "Postcode mismatch";
        } else if (numbersScore == 0 && inputTokens.getNumbers() != null && !inputTokens.getNumbers().isEmpty()) {
            rawScore = Math.min(rawScore, numberMismatchCap);
            capped = true;
            cappedReason = "Number mismatch";
        }

        int finalScore = (int) Math.round(rawScore);

        return new ScoringResult(finalScore, components, weights, capped, cappedReason);
    }

    /**
     * Score postcode match with graduated matching per System Spec.
     * - Exact match → 1.0
     * - Same sector (outward + first digit of inward) → 0.8
     * - Same district (outward code) → 0.6
     * - No match → 0.0
     */
    private double scorePostcode(String inputPostcode, String candidatePostcode) {
        if (inputPostcode == null || inputPostcode.isEmpty()) {
            return 0.0;
        }
        if (candidatePostcode == null || candidatePostcode.isEmpty()) {
            return 0.0;
        }

        if (inputPostcode.equals(candidatePostcode)) {
            return 1.0;
        }

        String inputOutward = extractOutwardCode(inputPostcode);
        String candidateOutward = extractOutwardCode(candidatePostcode);

        if (inputOutward.isEmpty() || candidateOutward.isEmpty()) {
            return 0.0;
        }

        String inputSector = extractSector(inputPostcode);
        String candidateSector = extractSector(candidatePostcode);

        if (!inputSector.isEmpty() && !candidateSector.isEmpty()
                && inputSector.equals(candidateSector)) {
            return 0.8;
        }

        if (inputOutward.equals(candidateOutward)) {
            return 0.6;
        }

        return 0.0;
    }

    private String extractOutwardCode(String postcode) {
        if (postcode == null) return "";
        String[] parts = postcode.trim().split("\\s+");
        return parts.length > 0 ? parts[0] : "";
    }

    private String extractSector(String postcode) {
        if (postcode == null) return "";
        String[] parts = postcode.trim().split("\\s+");
        if (parts.length < 2) return "";
        String outward = parts[0];
        String inward = parts[1];
        if (inward.isEmpty()) return "";
        return outward + " " + inward.charAt(0);
    }

    /**
     * Score number match (any common number counts as match).
     * - Both have numbers and match → 1.0
     * - Both have numbers but don't match → 0.0
     * - Both empty → 0.5 (neutral - don't penalize landmarks without house numbers)
     * - One has numbers, other doesn't → 0.0
     */
    private double scoreNumbers(List<String> inputNumbers, List<String> candidateNumbers) {
        boolean inputEmpty = inputNumbers == null || inputNumbers.isEmpty();
        boolean candidateEmpty = candidateNumbers == null || candidateNumbers.isEmpty();

        if (inputEmpty && candidateEmpty) {
            return 0.5;
        }
        if (inputEmpty || candidateEmpty) {
            return 0.0;
        }

        for (String num : inputNumbers) {
            if (candidateNumbers.contains(num)) {
                return 1.0;
            }
        }
        return 0.0;
    }

    /**
     * Score text using Weighted Jaccard similarity.
     */
    private double scoreText(List<String> inputText, List<String> candidateText) {
        if (inputText == null || inputText.isEmpty()) {
            return 0.0;
        }
        if (candidateText == null || candidateText.isEmpty()) {
            return 0.0;
        }

        Set<String> setA = new HashSet<>(inputText);
        Set<String> setB = new HashSet<>(candidateText);

        Set<String> union = new HashSet<>();
        union.addAll(setA);
        union.addAll(setB);

        double intersectWeight = 0.0;
        double unionWeight = 0.0;

        for (String token : union) {
            double weight = getTokenWeight(token);
            unionWeight += weight;
            if (setA.contains(token) && setB.contains(token)) {
                intersectWeight += weight;
            }
        }

        if (unionWeight == 0) {
            return 0.0;
        }

        return intersectWeight / unionWeight;
    }

    /**
     * Get IDF weight for a token.
     */
    private double getTokenWeight(String token) {
        return idfWeights.getOrDefault(token, 1.0);
    }

    /**
     * Internal class to hold scoring results.
     */
    public static class ScoringResult {
        private final int score;
        private final ScoringComponents components;
        private final ScoringWeights weights;
        private final boolean capped;
        private final String cappedReason;

        public ScoringResult(int score, ScoringComponents components, ScoringWeights weights,
                           boolean capped, String cappedReason) {
            this.score = score;
            this.components = components;
            this.weights = weights;
            this.capped = capped;
            this.cappedReason = cappedReason;
        }

        public int getScore() {
            return score;
        }

        public ScoringComponents getComponents() {
            return components;
        }

        public ScoringWeights getWeights() {
            return weights;
        }

        public boolean isCapped() {
            return capped;
        }

        public String getCappedReason() {
            return cappedReason;
        }
    }
}
