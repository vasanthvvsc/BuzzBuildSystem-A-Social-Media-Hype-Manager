package com.buzzbuild.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class: Parses raw message text and extracts all hashtags.
 *
 * A hashtag is defined as any word starting with '#' followed by
 * one or more alphanumeric characters or underscores.
 *
 * Examples:
 *   "#Messi scores again!"      → ["#Messi"]
 *   "#WorldCup2026 will be lit" → ["#WorldCup2026"]
 *   "Love #Cricket and #IPL"    → ["#Cricket", "#IPL"]
 */
public class HashtagParser {

    // Regex pattern: matches '#' followed by word characters (letters, digits, _)
    // \\b ensures we don't match partial words
    private static final Pattern HASHTAG_PATTERN = Pattern.compile("#\\w+");

    /**
     * Extract all hashtags from a message string.
     * Returns them normalized to lowercase for consistent frequency tracking.
     *
     * @param text The raw message text.
     * @return List of hashtags found, e.g. ["#messi", "#worldcup2026"]
     */
    public static List<String> extractHashtags(String text) {
        List<String> hashtags = new ArrayList<>();
        if (text == null || text.isEmpty()) return hashtags;

        Matcher matcher = HASHTAG_PATTERN.matcher(text);
        while (matcher.find()) {
            String tag = matcher.group().toLowerCase(); // normalize to lowercase
            if (!hashtags.contains(tag)) {
                hashtags.add(tag); // avoid duplicates in a single message
            }
        }
        return hashtags;
    }

    /**
     * Check if a piece of text contains a specific hashtag.
     * Case-insensitive comparison.
     *
     * @param text    The message text.
     * @param hashtag The hashtag to search for (with or without #).
     * @return true if the hashtag is found in the text.
     */
    public static boolean containsHashtag(String text, String hashtag) {
        if (text == null || hashtag == null) return false;
        String normalized = hashtag.startsWith("#") ? hashtag.toLowerCase() : "#" + hashtag.toLowerCase();
        return extractHashtags(text).contains(normalized);
    }

    /**
     * Normalizes a hashtag input — ensures it starts with '#' and is lowercase.
     * e.g., "Messi" → "#messi",  "#Kohli" → "#kohli"
     */
    public static String normalize(String hashtag) {
        if (hashtag == null || hashtag.isEmpty()) return "";
        hashtag = hashtag.trim().toLowerCase();
        return hashtag.startsWith("#") ? hashtag : "#" + hashtag;
    }
}
