package nz.ac.canterbury.seng302.homehelper.validation;
import java.util.regex.Pattern;

/**
 * Validates all fields in the address entered by the user
 *
 */
public class AddressValidator {
    static String StreetFieldRegex = "^([\\p{L}\\d]+(?:[-/\\d][\\p{L}\\d]+)*)((?!.*\\.{2,}|[-/])\\s([\\p{L}\\d.']+)[-]?([\\p{L}\\d.']+)*)+$";


    private static final Pattern VALID_ADDRESS_PATTERN = Pattern.compile(StreetFieldRegex);

    /**
     * Compares the street address for valid format and characters
     * @param address street address string entered by user when registering
     * @return true if the street address matches the pattern
     */
    public static boolean isValidStreetAddress(String address) {
        address = address.trim();
        return VALID_ADDRESS_PATTERN.matcher(address).matches();
    }
}
