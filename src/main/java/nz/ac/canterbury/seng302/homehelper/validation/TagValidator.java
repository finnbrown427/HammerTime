package nz.ac.canterbury.seng302.homehelper.validation;

import java.io.*;
import java.util.*;
import java.util.regex.Pattern;

import static java.util.Collections.replaceAll;


public class TagValidator {


     ArrayList<String> words = new ArrayList<>();

    public void loadConfigs() {
        String wordFilePath = System.getProperty("user.dir") + "/src/main/resources/profanity-list/words.csv";
        String line = "";

        try (BufferedReader br = new BufferedReader(new FileReader(new File(wordFilePath)))) {
            while ((line = br.readLine()) != null) {
                words.addAll(List.of(line.split(",")));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String substituteLeetspeak(String input) {
        return input.replaceAll("1", "i")
                .replaceAll("!", "i")
                .replaceAll("\\(", "c")
                .replaceAll("3", "e")
                .replaceAll("4", "a")
                .replaceAll("@", "a")
                .replaceAll("5", "s")
                .replaceAll("7", "t")
                .replaceAll("0", "o")
                .replaceAll("9", "g")
                .replaceAll("\\$", "s");
    }

    public boolean isProfaneTag(String tag) {
        List<String> tagArray = new ArrayList<>();
        tagArray.add(substituteLeetspeak(tag.replaceAll("!", ""))); // removes ! e.g. "shit!" -> "shit"
        tag = substituteLeetspeak(tag);
        tagArray.add(tag.replaceAll("[^a-zA-Z]", "").toLowerCase()); // removes everything except letters

        tag = tag.toLowerCase().replaceAll("[^a-zA-Z* ]", "");

        Collections.addAll(tagArray, tag.split(" "));
        char[] vowels = {'a', 'e', 'i', 'o', 'u'};
        for (char letter : vowels) {
            tagArray.add(tag.replace('*', letter));
        }

        for (String input : tagArray) {
            for (String profane : words) {
                if (profane.matches(input)) {
                    return true;
                }
            }
        }
        return false;
    }
}

