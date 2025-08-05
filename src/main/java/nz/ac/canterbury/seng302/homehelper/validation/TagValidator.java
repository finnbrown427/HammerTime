package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;

import java.io.*;
import java.util.*;
import java.util.regex.Pattern;

/**
 * The TagValidator class is responsible for checking if a given tag contains profanity.
 * It loads a list of profane words from a configuration file and provides functionality
 * to detect those words in different obfuscated forms (e.g., leetspeak or censored with '*').
 */
public class TagValidator {
    FormValidation formValidation = new FormValidation();
    ArrayList<String> words = new ArrayList<>();

    public TagValidator() {
        loadConfigs();
    }

    /**
     * Method performs tag validation for a number of scenarios
     * Tag names must contain at least 2 characters
     *
     * @param tagName Tag name to be validated
     * @param tagList the list of tags to which the tag is being added
     * @return Map with the error message (if any) and errored status
     */
    public Map<String, String> validateTag(String tagName, List<Tag> tagList) {
        boolean errored = false;
        String message = "";

        if (tagName == null || tagName.isEmpty()) {
            errored = true;
            message = "Tags must contain letters";

            Map<String, String> tagNameErrors = new HashMap<>();
            tagNameErrors.put("message", message);
            tagNameErrors.put("errored", String.valueOf(errored));
            return tagNameErrors;
        }

        if (tagName.length() > ValidationLimits.MAX_TAG_LENGTH){
            errored = true;
            message = "Tag name cannot not exceed " + ValidationLimits.MAX_TAG_LENGTH + " characters";

            Map<String, String> tagNameErrors = new HashMap<>();
            tagNameErrors.put("message", message);
            tagNameErrors.put("errored", String.valueOf(errored));
            return tagNameErrors;
        }

        tagName = tagName.trim();
        if (!formValidation.correctTagRequirements(tagName)) {
            errored = true;
            message = "Tags must contain letters";
        } else if (isProfaneTag(tagName)) {
            errored = true;
            message = "Tag is not following the system language standards";
        } else if (tagList.size() >= ValidationLimits.MAX_TAG_LIST_LENGTH) {
            errored = true;
            message = "You can only have 5 tags per renovation record";
        }

        Map<String, String> tagNameErrors = new HashMap<>();
        tagNameErrors.put("message", message);
        tagNameErrors.put("errored", String.valueOf(errored));
        return tagNameErrors;
    }

    /**
     * Loads a list of profane words from a CSV file located at:
     * src/main/resources/profanity-list/words.csv
     * Each line in the file can contain multiple comma-separated words.
     * Uses steam so it can work on deployment
     */
    public void loadConfigs() {
        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream("profanity-list/words.csv")) {

            if (is == null) {
                throw new FileNotFoundException("Could not find profanity-list/words.csv in resources.");
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = br.readLine()) != null) {
                    words.addAll(List.of(line.split(",")));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Converts common leetspeak characters into their alphabetic equivalents.
     * This helps to detect profane words written in disguised forms.
     *
     * @param input The input string potentially containing leetspeak
     * @return A cleaned version of the string with leetspeak characters substituted
     */
    private static String substituteLeetspeak(String input) {
        return input.replaceAll("1", "i")
                .replaceAll("!", "")
                .replaceAll("\\(", "c")
                .replaceAll("3", "e")
                .replaceAll("4", "a")
                .replaceAll("@", "a")
                .replaceAll("5", "s")
                .replaceAll("7", "t")
                .replaceAll("0", "o")
                .replaceAll("9", "g")
                .replaceAll("\\$", "s")
                .replaceAll("ā", "a")
                .replaceAll("ē", "e")
                .replaceAll("ī", "i")
                .replaceAll("ō", "o")
                .replaceAll("ū", "u")
                .replaceAll("ä", "a")
                .replaceAll("ë", "e")
                .replaceAll("ï", "i")
                .replaceAll("ö", "o")
                .replaceAll("ü", "u")
                .replaceAll("Ä", "A")
                .replaceAll("Ë", "E")
                .replaceAll("Ï", "I")
                .replaceAll("Ö", "O")
                .replaceAll("Ü", "U")
                .replaceAll("Ā", "A")
                .replaceAll("Ē", "E")
                .replaceAll("Ī", "I")
                .replaceAll("Ō", "O")
                .replaceAll("Ū", "U");
    }

    /**
     * Checks whether a given tag contains any profane word from the loaded list.
     * It uses multiple heuristics including leetspeak substitution, symbol removal,
     * and wildcard ('*') replacement to improve detection accuracy.
     *
     * @param tag The input tag string to validate
     * @return true if the tag contains profanity; false otherwise
     */
    public boolean isProfaneTag(String tag) {
        List<String> tagArray = new ArrayList<>();

        tagArray.add(substituteLeetspeak(tag));

        tag = substituteLeetspeak(tag);
        tagArray.add(tag.replaceAll("[^a-zA-Z]", "").toLowerCase());

        tag = tag.toLowerCase().replaceAll("[^a-zA-Z* ]", "");

        Collections.addAll(tagArray, tag.split(" "));

        char[] vowels = {'a', 'e', 'i', 'o', 'u'};
        for (char letter : vowels) {
            tagArray.add(tag.replace('*', letter));
        }

        for (String input : tagArray) {
            for (String profane : words) {
                String literalPatternStr = Pattern.quote(input);
                if (profane.matches(literalPatternStr)) {
                    return true; // Profane match found
                }
            }
        }

        return false;
    }
}
