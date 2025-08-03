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
    private static final String cityRegex = "^(?!.*[ '-]{2,})\\p{L}+(?:[ '-]\\p{L}+)*$";
    private static final String countryRegex = "^( |\\p{L}+(?:[ '\\-’]\\p{L}+)*)$";
    private static final String postcodeRegex = "^(?=[^ ]* ?[^ ]*$)[\\p{L}0-9 ]+$";

    private static final Pattern VALID_ADDRESS_PATTERN = Pattern.compile(StreetFieldRegex);
    private static final Pattern VALID_SUBURB_PATTERN = Pattern.compile(suburbRegex1);
    private static final Pattern VALID_CITY_PATTERN = Pattern.compile(cityRegex);
    private static final Pattern VALID_COUNTRY_PATTERN = Pattern.compile(countryRegex);
    private static final Pattern VALID_POSTCODE_PATTERN = Pattern.compile(postcodeRegex);


    /**
     * Validates the address fields entered by the user
     * @param streetAddress street address string entered by user
     * @param suburb  string entered by user
     * @param city  string entered by user
     * @param country  string entered by user
     * @param postcode  string entered by user
     * @param errored the errored variable that is passed in from the controller
     * @param model  the model from the HTML to pass error messages back to the user
     * @return true if any of the address fields are invalid or if errored was previously true
     */
    public boolean isInvalidAddress(String streetAddress, String suburb, String city, String country, String postcode, boolean errored, Model model) {
        if (streetAddress.trim().isEmpty() && suburb.trim().isEmpty() && city.trim().isEmpty() && country.isEmpty() && postcode.isEmpty()) {
            return errored;
        } else {
            errored = isInvalidStreetAddress(streetAddress, errored, model);
            errored = isInvalidSuburb(suburb, errored, model);
            errored = isInvalidCity(city, errored, model);
            errored = isInvalidCountry(country, errored, model);
            errored = isInvalidPostcode(postcode, errored, model);
            return errored;
        }
    }

    /**
     * Compares the street address for valid format and characters
     * @param streetAddress street address string entered by user when registering
     * @param errored the errored variable that is passed in from the controller
     * @param model  the model from the HTML to pass error messages back to the user
     * @return true if the street address matches the pattern
     */
    public boolean isInvalidStreetAddress(String streetAddress, boolean errored, Model model) {
        streetAddress = streetAddress.trim();

        if (streetAddress.length() > ValidationLimits.MAX_STREET_ADDRESS_LENGTH) {
            model.addAttribute("streetAddressError", "Street address exceeds maximum length of " + ValidationLimits.MAX_STREET_ADDRESS_LENGTH + " characters.");
            model.addAttribute("streetAddressClass", "is-invalid");
            errored = true;
        }

        // If the address contains a number, apply strict validation to match U18 AC6
        boolean containsNumber = streetAddress.matches(".*\\d.*");
        String strictRegex = "^[\\p{L}\\p{N}\\s\\-'.’]+$";

        if (streetAddress.isEmpty() || (containsNumber && !streetAddress.matches(strictRegex))) {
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

        //Suburb is an optional field and can be left blank
        if (suburb.isEmpty()) {
            return errored;
        }
        if (!VALID_SUBURB_PATTERN.matcher(suburb).matches()) {
            model.addAttribute("suburbError", "Suburb contains invalid characters.");
            model.addAttribute("suburbClass", "is-invalid");
            errored = true;
        }
        if (suburb.length() > ValidationLimits.MAX_SUBURB_LENGTH) {
            model.addAttribute("suburbError", "Suburb exceeds maximum length of " + ValidationLimits.MAX_SUBURB_LENGTH + " characters.");
            model.addAttribute("suburbClass", "is-invalid");
            errored = true;
        }
        return errored;
    }

    /**
     * Validates the input country name against a predefined pattern to ensure it contains only valid characters.
     * The validation trims leading and trailing whitespace from the input and updates the model with error
     * attributes if the city name is invalid. Characters others than letters, hyphen, apostrophe, number, space, dot not allowed
     * @param country the country name provided by user
     * @param errored  a boolean flag indicating whether an error has already been detected; will be set to true if validation fails.
     * @param model the Spring MVC Model used to pass attributes to the view, where error messages and CSS classes are added when invalid.
     * @return the updated boolean flag indicating whether the input is invalid (true if invalid).
     */
    public boolean isInvalidCountry(String country, boolean errored, Model model) {
        if (country.isEmpty()) {
            model.addAttribute("countryError", "Country is required.");
            model.addAttribute("countryClass", "is-invalid");
            return true;
        }

        if (!VALID_COUNTRY_PATTERN.matcher(country).matches()) {
            model.addAttribute("countryError", "Country contains invalid characters.");
            model.addAttribute("countryClass", "is-invalid");
            errored = true;
        }
        if (country.length() > ValidationLimits.MAX_COUNTRY_LENGTH) {
            model.addAttribute("countryError", "Country exceeds maximum length of " + ValidationLimits.MAX_COUNTRY_LENGTH + " characters.");
            model.addAttribute("countryClass", "is-invalid");
            errored = true;
        }
        return errored;
    }

    /**
     * Validates the input city name against a predefined pattern to ensure it contains only valid characters.
     * The validation trims leading and trailing whitespace from the input and updates the model with error
     * attributes if the city name is invalid.  Characters others than letters, hyphen, apostrophe, space not allowed.
     *
     * @param city     The city name input provided by the user.
     * @param errored  A boolean flag indicating whether an error has already been detected; will be set to true if validation fails.
     * @param model    The Spring MVC Model used to pass attributes to the view, where error messages and CSS classes are added when invalid.
     * @return         The updated boolean flag indicating whether the input is invalid (true if invalid).
     */
    public boolean isInvalidCity(String city, boolean errored, Model model) {
        city = city.trim();
        //city can't be an empty string
        if (city.isEmpty()) {
            errored = true;
            model.addAttribute("cityError", "City contains invalid characters.");
            model.addAttribute("cityClass", "is-invalid");
        }
        if (!VALID_CITY_PATTERN.matcher(city).matches()) {
            model.addAttribute("cityError", "City contains invalid characters.");
            model.addAttribute("cityClass", "is-invalid");
            errored = true;
        }
        if (city.length() > ValidationLimits.MAX_CITY_LENGTH) {
            model.addAttribute("cityError", "City exceeds maximum length of " + ValidationLimits.MAX_CITY_LENGTH + " characters.");
            model.addAttribute("cityClass", "is-invalid");
            errored = true;
        }
        return errored;
    }

    /**
     * Validates the input postcode against a predefined pattern to ensure it contains only valid characters.
     * The validation trims leading and trailing whitespace from the input and updates the model with error
     * attributes if the postcode is invalid. Characters others than letters, hyphens, numbers and more than one space are not allowed
     * @param postcode the postcode provided by user
     * @param errored  a boolean flag indicating whether an error has already been detected; will be set to true if validation fails.
     * @param model the Spring MVC Model used to pass attributes to the view, where error messages and CSS classes are added when invalid.
     * @return the updated boolean flag indicating whether the input is invalid (true if invalid).
     */
    public boolean isInvalidPostcode(String postcode, boolean errored, Model model) {
        if (postcode.isEmpty()) {
            model.addAttribute("postcodeError", "Postcode is required.");
            model.addAttribute("postcodeClass", "is-invalid");
            return true;
        }

        if (!VALID_POSTCODE_PATTERN.matcher(postcode).matches()) {
            model.addAttribute("postcodeError", "Postcode contains invalid characters.");
            model.addAttribute("postcodeClass", "is-invalid");
            errored = true;
        }
        if (postcode.length() > ValidationLimits.MAX_POST_CODE_LENGTH) {
            model.addAttribute("postcodeError", "Postcode exceeds maximum length of " + ValidationLimits.MAX_POST_CODE_LENGTH + " characters.");
            model.addAttribute("postcodeClass", "is-invalid");
            errored = true;
        }
        return errored;
    }
}
