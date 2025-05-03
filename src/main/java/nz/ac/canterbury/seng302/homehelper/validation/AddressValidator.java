package nz.ac.canterbury.seng302.homehelper.validation;
import java.util.regex.Pattern;

/**
 * Validates all fields in the address entered by the user
 * ChatGPT was used to refine the regex pattern to make sure that it worked correctly for all our test edge cases.
 */
public class AddressValidator {
    static String StreetFieldRegex = "^(PO Box \\d{1,6}" + "|(?!.*(?:\\.{2,}|\\s{2,}|-{2,}|/{2,}|\\t|\\n|(?<!\\p{L})\\.(?!\\p{L})))" + "(?=.{4,})" + "((\\d+[\\p{L}\\d/'’\\-]*\\s+(?:[\\p{L}\\d.'’\\-/]+\\s*)+)" + "|" + "((?:[\\p{L}\\d.'’\\-/]+\\s+)+\\d+[\\p{L}\\d.'’\\-/]*)))$";
//    static String suburbRegex = "^[A-Za-z0-9\\s\\u00C0-\\u00FF\\u0100-\\u017F\\u02BB\\u0300-\\u036F\\-']+$";
    static String suburbRegex = "^[\\p{L}0-9]+(?:[ '\\-][\\p{L}0-9]+)*$";
    static String suburbRegex1 = "^[\\p{L}0-9]+(?:[ '\\-][\\p{L}0-9]+)*$";


    private static final Pattern VALID_ADDRESS_PATTERN = Pattern.compile(StreetFieldRegex);
    private static final Pattern VALID_SUBURB_PATTERN = Pattern.compile(suburbRegex1);

    /**
     * Compares the street address for valid format and characters
     * @param address street address string entered by user when registering
     * @return true if the street address matches the pattern
     */
    public static boolean isValidStreetAddress(String address) {
        address = address.trim();
        return VALID_ADDRESS_PATTERN.matcher(address).matches();
    }

    /**
     * Compares the suburb address for valid format and characters
     * @param suburb  string entered by user when registering
     * @return true if the suburb matches the pattern
     */
    public static boolean isValidSuburb(String suburb) {
        suburb = suburb.trim();
        return VALID_SUBURB_PATTERN.matcher(suburb).matches();
    }
}
