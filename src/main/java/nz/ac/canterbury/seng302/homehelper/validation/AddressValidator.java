package nz.ac.canterbury.seng302.homehelper.validation;
import org.springframework.ui.Model;

import java.util.regex.Pattern;

/**
 * Validates all fields in the address entered by the user
 * ChatGPT was used to refine the regex pattern to make sure that it worked correctly for all our test edge cases.
 */
public class AddressValidator {
    private static final String StreetFieldRegex = "^(PO Box \\d{1,6}" + "|(?!.*(?:\\.{2,}|\\s{2,}|-{2,}|/{2,}|\\t|\\n|(?<!\\p{L})\\.(?!\\p{L})))" + "(?=.{4,})" + "((\\d+[\\p{L}\\d/'’\\-]*\\s+(?:[\\p{L}\\d.'’\\-/]+\\s*)+)" + "|" + "((?:[\\p{L}\\d.'’\\-/]+\\s+)+\\d+[\\p{L}\\d.'’\\-/]*)))$";
    private static final String suburbRegex1 = "^[\\p{L}0-9]+(?:[ '\\-][\\p{L}0-9]+)*$";
    private static final String countryRegex = "^[\\p{L}0-9.]+(?:[ '\\-][\\p{L}0-9.]+)*$";

    private static final Pattern VALID_ADDRESS_PATTERN = Pattern.compile(StreetFieldRegex);
    private static final Pattern VALID_SUBURB_PATTERN = Pattern.compile(suburbRegex1);
    private static final Pattern VALID_COUNTRY_PATTERN = Pattern.compile(countryRegex);

    /**
     * Compares the street address for valid format and characters
     * @param address street address string entered by user when registering
     * @param errored the errored variable that is passed in from the controller
     * @param model  the model from the HTML to pass error messages back to the user
     * @return true if the street address matches the pattern
     */
    public boolean isInvalidStreetAddress(String address, boolean errored, Model model) {

        address = address.trim();
        if (!VALID_ADDRESS_PATTERN.matcher(address).matches()) {
            model.addAttribute("streetAddressError", "Street address contains invalid characters.");
            model.addAttribute("streetAddressClass", "is-invalid");
            errored = true;
        }
        return errored;
    }

    /**
     * Compares the suburb address for valid format and characters
     * @param suburb  string entered by user when registering
     * @param errored the errored variable that is passed in from the controller
     * @param model  the model from the HTML to pass error messages back to the user
     * @return true if the suburb matches the pattern
     */
    public boolean isInvalidSuburb(String suburb, boolean errored, Model model) {
        suburb = suburb.trim();

        //Suburb is an optionl field and can be left blank
        if (suburb.isEmpty()) {
            return errored;
        }
        if (!VALID_SUBURB_PATTERN.matcher(suburb).matches()) {
            model.addAttribute("suburbError", "Suburb contains invalid characters.");
            model.addAttribute("suburbClass", "is-invalid");
            errored = true;
        }
        return errored;
    }

    public boolean isInvalidCountry(String country, boolean errored, Model model) {
        country = country.trim();

        if (!VALID_COUNTRY_PATTERN.matcher(country).matches()) {
            model.addAttribute("countryError", "Country contains invalid characters.");
            model.addAttribute("countryClass", "is-invalid");
            errored = true;
        }
        return errored;

    }
}
