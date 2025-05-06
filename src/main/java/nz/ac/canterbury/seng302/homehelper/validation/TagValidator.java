package nz.ac.canterbury.seng302.homehelper.validation;

import java.io.*;
import java.util.*;

import static java.util.Collections.replaceAll;


public class TagValidator {

    static int largestWordLength = 0;
    static ArrayList<String> words = new ArrayList<>();

    public static void loadConfigs() {
        String wordFilePath = System.getProperty("user.dir") + "/src/main/resources/profanity-list/words.csv";
        String line = "";

        try (BufferedReader br = new BufferedReader(new FileReader(new File(wordFilePath)))) {
            while ((line = br.readLine()) != null) {
                words.addAll(List.of(line.split(",")));
                for (String word : words) {
                    largestWordLength = Math.max(word.length(), largestWordLength);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean isProfaneTag(String tag) {

        //modify tag
        tag = tag.replaceAll("1", "i");
        tag = tag.replaceAll("!", "i");
        tag = tag.replaceAll("3", "e");
        tag = tag.replaceAll("4", "a");
        tag = tag.replaceAll("@", "a");
        tag = tag.replaceAll("5", "s");
        tag = tag.replaceAll("7", "t");
        tag = tag.replaceAll("0", "o");
        tag = tag.replaceAll("9", "g");
        tag = tag.replaceAll("\\$", "s");

        tag = tag.toLowerCase().replaceAll("[^a-zA-Z ]", "");

        List<String> tagArray = new ArrayList<>();
        Collections.addAll(tagArray, tag.split(" "));
        tagArray.add(tag);

        for (int i = 0; i < tagArray.size(); i++) {
            String word = tagArray.get(i);
            if (words.contains(word)) {
                return true;
            }
        }
        return false;
    }


    public static void main(String[] args) {
        System.out.println(TagValidator.isProfaneTag("fuck"));
    }
}

