package app.service;

import app.model.AddressTokens;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service to normalize and tokenize addresses.
 * Ported from JavaScript implementation.
 */
@Service
public class AddressNormalizer {

    // UK postcode pattern: 1-2 letters, 1-2 digits, optional letter, space, digit, 2 letters
    private static final Pattern POSTCODE_PATTERN =
        Pattern.compile("[A-Z]{1,2}\\d{1,2}[A-Z]?\\s+\\d[A-Z]{2}");

    // Number pattern for house/flat numbers (captures numeric part from 221B, etc.)
    private static final Pattern NUMBER_PATTERN = Pattern.compile("\\b(\\d+)[A-Z]?\\b");

    /**
     * Normalize an address string.
     * - Uppercase
     * - Remove punctuation (except spaces)
     * - Collapse multiple spaces
     * - Expand common abbreviations
     */
    public String normalize(String address) {
        if (address == null) {
            return "";
        }

        String norm = address.toUpperCase()
            .replace(".", "")
            .replace(",", "")
            .replace("'", "")
            .replaceAll("\\s+", " ")
            .trim();

        // Expand abbreviations (as per JS implementation)
        norm = expandAbbreviations(norm);

        return norm;
    }

    /**
     * Expand common UK address abbreviations.
     */
    private String expandAbbreviations(String address) {
        // Use word boundaries to match whole words only
        return address
            .replaceAll("\\bST\\b", "STREET")
            .replaceAll("\\bRD\\b", "ROAD")
            .replaceAll("\\bAVE\\b", "AVENUE")
            .replaceAll("\\bDR\\b", "DRIVE")
            .replaceAll("\\bLN\\b", "LANE")
            .replaceAll("\\bCT\\b", "COURT")
            .replaceAll("\\bPL\\b", "PLACE");
    }

    /**
     * Tokenize a normalized address into components.
     * Extracts: postcode, numbers, and text tokens.
     */
    public AddressTokens tokenize(String normalizedAddress) {
        if (normalizedAddress == null || normalizedAddress.isEmpty()) {
            return new AddressTokens("", new ArrayList<>(), new ArrayList<>());
        }

        String postcode = extractPostcode(normalizedAddress);
        String addressNoPostcode = normalizedAddress;

        if (postcode != null && !postcode.isEmpty()) {
            addressNoPostcode = normalizedAddress.replace(postcode, "").trim();
        } else {
            postcode = "";
        }

        List<String> numbers = extractNumbers(addressNoPostcode);
        List<String> text = extractTextTokens(addressNoPostcode);

        return new AddressTokens(postcode, numbers, text);
    }

    /**
     * Extract UK postcode from address.
     */
    private String extractPostcode(String address) {
        Matcher matcher = POSTCODE_PATTERN.matcher(address);
        if (matcher.find()) {
            return matcher.group();
        }
        return "";
    }

    /**
     * Extract all numbers from address (house numbers, flat numbers, etc.).
     * Handles patterns like "221B" by extracting "221".
     */
    private List<String> extractNumbers(String address) {
        List<String> numbers = new ArrayList<>();
        Matcher matcher = NUMBER_PATTERN.matcher(address);
        while (matcher.find()) {
            // Group 1 contains just the numeric part
            numbers.add(matcher.group(1));
        }
        return numbers;
    }

    /**
     * Extract text tokens (words that are not numbers or postcodes).
     */
    private List<String> extractTextTokens(String address) {
        List<String> tokens = new ArrayList<>();
        // Remove non-alphanumeric except spaces
        String cleaned = address.replaceAll("[^A-Z0-9 ]", "");
        String[] parts = cleaned.split("\\s+");

        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            // Skip pure numbers (handled in numbers extraction)
            if (part.matches("^\\d+[A-Z]?$")) {
                continue;
            }
            tokens.add(part);
        }
        return tokens;
    }
}
