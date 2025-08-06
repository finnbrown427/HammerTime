package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.validation.AddressValidator;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.springframework.ui.Model;


/**
 * Chat GPT was used to help with test cases
 */
class AddressValidationTest {

    AddressValidator addressValidator;
    boolean errored;

    private Model model;

    String VALID_STREET_ADDRESS = "123 Main Street";
    String VALID_SUBURB = "Auckland";
    String VALID_CITY = "Auckland";
    String VALID_COUNTRY = "New Zealand";
    String VALID_POSTCODE = "1234";

    @BeforeEach
    public void setUp() {
        addressValidator = new AddressValidator();
        errored = false;
        model = Mockito.mock(Model.class);
    }


    @ParameterizedTest
    @CsvSource({
            // Chat gpt helped with these test cases

            // Valid input
            "'123 Main St.', true",
            "'4B Elm Street', true",
            "'123 Élysée Ave.', true",
            "'1-3 Clyde Road', true",
            "'12 Sir William Pickering Drive', true",
            "'123 King's Rd.', true",
            "'123 O’Connell Street', true", // Unicode apostrophe
            "'PO Box 17999', true", // Contains number + letters
            "'1/133 Clyde Road', false", // Slash is invalid
            "'1-2/3-4 Complex Blvd', false", // Slash invalid
            "'1 . Main Street', true", // space+dot allowed
            "'1', true", // Just a number is okay
            "'1  Main  Street', true", // double spaces allowed (new rule doesn't restrict spaces)

            // Valid: No number → anything allowed
            "'Main@Street', true",
            "'Invalid#Address', true",
            "'!@#$%^&*()', true",
            "'', false",
            "'.. 1 main street', true",
            "'emoji \uD83D\uDE01', true",

            // Invalid: Has number & invalid char
            "'1 Main Street @@@', false",
            "'123 Main St!', false",
            "'1 Main Street?', false",
            "'1M@in Street', false",
            "'123 Address$', false",
            "'1/2-4 Broadway Rd.', false", // slash not allowed
            "'1111111111111111$', false", // contains invalid char $

            // Length validation

            // Valid: Length is okay
            "'66 aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" +
                    "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa', true",

            // Invalid: Length exceeds limit
            "'66 aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" +
                    "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" +
                    "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" +
                    "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" +
                    "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" +
                    "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" +
                    "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" +
                    "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa', false"
    })
    void testAddressValidation(String address, boolean expectedValid) {
        boolean invalidAddress = addressValidator.isInvalidStreetAddress(address, errored, model);
        Assertions.assertEquals(expectedValid, !invalidAddress, "Address validation failed for: " + address);
    }

    @ParameterizedTest
    @CsvSource({
            // Valid test cases (successful suburbs)
            "'Māngere', true",              // Māori name with macron
            "'aBpkFXMAGEAKMGdGMRUpxZMEUyPfMhDCLtUPxqnARSqBNBpUmmGbbRzVexhAvKtqYDiDJcSQRSUhYFPzuBbjPtdpgnNZTHBHmbuWUxkKmUbqbQTJzTZAXVinZmRNTnZD', true",  // 128 characters long
            "'Tāmaki', true",               // Māori name with macron
            "'Wellington', true",           // Standard suburb name
            "'Auckland Central', true",     // City center name
            "'Hāwera', true",               // Māori name with macron
            "'Mount Eden', true",           // Suburb name with space
            "'Takapuna', true",             // Māori name without macron
            "'Papakura', true",             // Valid suburban name
            "'Queenstown', true",           // Standard suburb name
            "'Rēweti', true",               // Māori name with macron
            "'Mānukau', true",              // Māori name with macron
            "'Mount Roskill', true",        // Name with space
            "'Bay of Plenty', true",        // Name with space
            "'Bjørnson', true",             // Name with umlaut
            "'Pukekohe', true",             // Māori name without macron
            "'Onehunga', true",             // Māori name without macron
            "'Hataitai', true",             // Māori name without macron
            "'Óbidos', true",               // Accented character (Ó)
            "'Tauranga', true",             // Standard name
            "'Upper Hutt', true",           // Name with space
            "'Newtown', true",              // Standard suburb name
            "'Bluff', true",                // Standard name
            "'2-4 Grey Lynn', true",        // Suburb with street/compound number
            "'L''Esplanade', true",         // valid apostrophe placement
            "'Zürich Park', true",           // valid character (Unicode characters allowed)
            "'Street123', true",            // valid with numbers
            "'New-Lynn', true",              //single hyphen
            "'', true",                 // Empty input


            // Invalid test cases (unsuccessful suburbs)
            "'Main@Street', false",         // Invalid @ symbol
            "'aBpkFXMAGEAKMGdGMRUpxZMEUyPfMhDCLtUPxqnARSqBNBpUmmGbbRzVexhAvKtqYDiDJcSQRSUhYFPzuBbjPtdpgnNZTHBHmbuWUxkKmUbqbQTJzTZAXVinZmRNTnZDw', false",  // 129 characters long
            "'/Victoria', false",           // invalid character
            "'1/2-4 Broadway@ Rd.', false", // Invalid @ symbol in the middle
            "'#Bayside', false",            // Invalid starting character '#'
            "'!Hillside', false",           // Invalid starting character '!'
            "'123 Main St.', false",        // Invalid starting number without street name
            "'*Mount Eden', false",         // Invalid character '*' in suburb
            "'Wang$ton', false",            // Invalid $ symbol
            "'F@rndale', false",            // Invalid character '@'
            "'Rēweti Rd@', false",          // Invalid @ symbol at the end
            "'St. George', false",          // Period in street name, incorrect formatting
            "'1-2-3 J@mes St.', false",     // Invalid character '@' in the middle
            "'3!4 Victoria Rd', false",     // Invalid character '!'
            "'King St.', false",            // Period at the end of street name
            "'Main!! Street', false",       // Double exclamation marks
            "'4/5 Main Rd #1', false",      // Invalid '#' symbol
            "'London_Street', false",       // Invalid character '_'
            "'Queen~Street', false",        // Invalid tilde '~'
            "'1-2 St. James Ave', false",   // Period after street number
            "'Upper! Hutt', false",         // Invalid '!' character in the middle
            "'Lions$Park', false",          // Invalid '$' symbol
            "'Po#no Rd.', false",           // Invalid '#' symbol
            "'.Auckland', false",           // Invalid starting dot '.'
            "'-Wellington', false",         // Invalid starting hyphen
            "'3@3 Brighton Ave', false",     // Invalid character '@'
            "'123 Street* Rd', false",      // Invalid character '*'
            "'1-2-3 Park Street...', false", // Ellipsis at the end
            "'1 P@rk Road', false",         // Invalid character '@'
            "'#Titirangi', false",          // Invalid starting character '#'
            "'-1 Remuera Rd', false",       // Invalid leading hyphen
            "'123 Main St..', false",       // Double dots after street name
            "'New--Lynn', false",            //double hyphen
            "'Mt  victoria', false",          // double spaces
            "'L''''Esplanade', false",          //double apostrophes (with escape chars)
            "'\uD83D\uDE01', false"         //emoji is not allowed
    })
    void testSuburbValidation(String suburb, boolean expectedValid) {
        boolean invalidSuburb = addressValidator.isInvalidSuburb(suburb, errored, model);
        Assertions.assertEquals(expectedValid, !invalidSuburb, "Address validation failed for: " + suburb);
    }

    @ParameterizedTest
    @CsvSource({
//             Valid test cases
            "Māngere, true",
            "New York, true",
            "St-Louis, true",
            "O'Connor, true",
            "San Francisco, true",
            "L'Île-d'Orléans, true",
            "São Paulo, true",
            "Kraków, true",
            "Düsseldorf, true",
            "             cityWithleadingwhitespaces, true",
            "city-with-hyphens, true",
            "Cité-Du-Québec, true",
            "Nîmes, true",
            "Zürich, true",
            "İstanbul, true",
            "København, true",
            "Montréal, true",
            "Bogotá, true",
            "Cape Town, true",
            "City With Spaces, true",              // spaces inside
            "'aBpkFXMAGEAKMGdGMRUpxZMEUyPfMhDCLtUPxqnARSqBNBpUmmGbbRzVexhAvKtqYDiDJcSQRSUhYFPzuBbjPtdpgnNZTHBHmbuWUxkKmUbqbQTJzTZAXVinZmRNTnZD', true",  // 128 characters long

//             Invalid test cases
            "New--York, false",                   // double hyphen
            "'aBpkFXMAGEAKMGdGMRUpxZMEUyPfMhDCLtUPxqnARSqBNBpUmmGbbRzVexhAvKtqYDiDJcSQRSUhYFPzuBbjPtdpgnNZTHBHmbuWUxkKmUbqbQTJzTZAXVinZmRNTnZDw', false",  // 129 characters long
            "citywitha!, false",                   // special character '!'
            "citywith2.., false",                  // consecutive dots
            "citywith2..inthemiddle, false",      // dots in middle
            "O''Connor, false",                    // double apostrophe
            "Los  Angeles, false",                 // double space
            "--London, false",                      // starts with hyphen
            "city123, false",
            "Paris!, false",                        // exclamation mark
            "123City, false",                       // starts with numbers
            "City@Name, false",                     // special character '@'
            "'''', false",                          // only apostrophes
            "'''''', false",                        // multiple apostrophes
            " -London, false",                      // leading space + hyphen
            "London- , false",                      // hyphen + trailing space
            "City--Name, false",                    // double hyphens
            "City--Name, false",                    // double hyphens
            "City..Name, false",                     // consecutive dots
            "City!Name, false",                      // invalid character
            "City@Name, false",                      // invalid character '@'
            "1234, false",                          // only numbers
            "' ', false",                            // only whitespace
            "'''', false",                // only one apostrophe needs to be escaped and wrapped in single quotes
            "'''''', false",               // multiple apostrophes
            " -London, false",
            "London- , false",
            "'\uD83D\uDE01', false"         //emoji is not allowed
    })
    void testCityValidation(String city, boolean expectedValid) {
        boolean invalidCity = addressValidator.isInvalidCity(city, errored, model);
        Assertions.assertEquals(!expectedValid, invalidCity, "City validation failed for: " + city);
    }


    @ParameterizedTest
    @CsvSource({
            // Valid
            "'Afghanistan', true",
            "'Albania', true",
            "'Algeria', true",
            "'Andorra', true",
            "'Angola', true",
            "'Antigua and Barbuda', true",
            "'Argentina', true",
            "'Armenia', true",
            "'Australia', true",
            "'Austria', true",
            "'Azerbaijan', true",
            "'Bahamas', true",
            "'Bahrain', true",
            "'Bangladesh', true",
            "'Barbados', true",
            "'Belarus', true",
            "'Belgium', true",
            "'Belize', true",
            "'Benin', true",
            "'Bhutan', true",
            "'Bolivia', true",
            "'Bosnia and Herzegovina', true",
            "'Botswana', true",
            "'Brazil', true",
            "'Brunei Darussalam', true",
            "'Bulgaria', true",
            "'Burkina Faso', true",
            "'Burundi', true",
            "'Cabo Verde', true",
            "'Cambodia', true",
            "'Cameroon', true",
            "'Canada', true",
            "'Central African Republic', true",
            "'Chad', true",
            "'Chile', true",
            "'China', true",
            "'Colombia', true",
            "'Comoros', true",
            "'Congo', true",
            "'Costa Rica', true",
            "'Côte d''Ivoire', true", // Gotta use 2 apostrophes to escape them so test recognises them
            "'Croatia', true",
            "'Cuba', true",
            "'Cyprus', true",
            "'Czechia', true",
            "'Democratic People''s Republic of Korea', true", // Gotta use 2 apostrophes to escape them so test recognises them
            "'Democratic Republic of the Congo', true",
            "'Denmark', true",
            "'Djibouti', true",
            "'Dominica', true",
            "'Dominican Republic', true",
            "'Ecuador', true",
            "'Egypt', true",
            "'El Salvador', true",
            "'Equatorial Guinea', true",
            "'Eritrea', true",
            "'Estonia', true",
            "'Eswatini', true",
            "'Ethiopia', true",
            "'Federated States of Micronesia', true",
            "'Fiji', true",
            "'Finland', true",
            "'France', true",
            "'Gabon', true",
            "'Gambia', true",
            "'Georgia', true",
            "'Germany', true",
            "'Ghana', true",
            "'Greece', true",
            "'Grenada', true",
            "'Guatemala', true",
            "'Guinea', true",
            "'Guinea-Bissau', true",
            "'Guyana', true",
            "'Haiti', true",
            "'Holy See', true",
            "'Honduras', true",
            "'Hungary', true",
            "'Iceland', true",
            "'India', true",
            "'Indonesia', true",
            "'Iran', true",
            "'Iraq', true",
            "'Ireland', true",
            "'Israel', true",
            "'Italy', true",
            "'Jamaica', true",
            "'Japan', true",
            "'Jordan', true",
            "'Kazakhstan', true",
            "'Kenya', true",
            "'Kiribati', true",
            "'Kuwait', true",
            "'Kyrgyzstan', true",
            "'Lao People''s Democratic Republic', true", // Gotta use 2 apostrophes to escape them so test recognises them
            "'Latvia', true",
            "'Lebanon', true",
            "'Lesotho', true",
            "'Liberia', true",
            "'Libya', true",
            "'Liechtenstein', true",
            "'Lithuania', true",
            "'Luxembourg', true",
            "'Madagascar', true",
            "'Malawi', true",
            "'Malaysia', true",
            "'Maldives', true",
            "'Mali', true",
            "'Malta', true",
            "'Marshall Islands', true",
            "'Mauritania', true",
            "'Mauritius', true",
            "'Mexico', true",
            "'Monaco', true",
            "'Mongolia', true",
            "'Montenegro', true",
            "'Morocco', true",
            "'Mozambique', true",
            "'Myanmar', true",
            "'Namibia', true",
            "'Nauru', true",
            "'Nepal', true",
            "'Netherlands', true",
            "'New Zealand', true",
            "'Nicaragua', true",
            "'Niger', true",
            "'Nigeria', true",
            "'North Macedonia', true",
            "'Norway', true",
            "'Oman', true",
            "'Pakistan', true",
            "'Palau', true",
            "'Panama', true",
            "'Papua New Guinea', true",
            "'Paraguay', true",
            "'Peru', true",
            "'Philippines', true",
            "'Poland', true",
            "'Portugal', true",
            "'Qatar', true",
            "'Republic of Korea', true",
            "'Republic of Moldova', true",
            "'Romania', true",
            "'Russian Federation', true",
            "'Rwanda', true",
            "'Saint Kitts and Nevis', true",
            "'Saint Lucia', true",
            "'Saint Vincent and the Grenadines', true",
            "'Samoa', true",
            "'San Marino', true",
            "'Sao Tome and Principe', true",
            "'Saudi Arabia', true",
            "'Senegal', true",
            "'Serbia', true",
            "'Seychelles', true",
            "'Sierra Leone', true",
            "'Singapore', true",
            "'Slovakia', true",
            "'Slovenia', true",
            "'Solomon Islands', true",
            "'Somalia', true",
            "'South Africa', true",
            "'South Sudan', true",
            "'Spain', true",
            "'Sri Lanka', true",
            "'Sudan', true",
            "'Suriname', true",
            "'Sweden', true",
            "'Switzerland', true",
            "'Syrian Arab Republic', true",
            "'Tajikistan', true",
            "'Thailand', true",
            "'Timor-Leste', true",
            "'Togo', true",
            "'Tonga', true",
            "'Trinidad and Tobago', true",
            "'Tunisia', true",
            "'Türkiye', true",
            "'Turkmenistan', true",
            "'Tuvalu', true",
            "'Uganda', true",
            "'Ukraine', true",
            "'United Arab Emirates', true",
            "'United Kingdom of Great Britain and Northern Ireland', true",
            "'United Republic of Tanzania', true",
            "'United States of America', true",
            "'Uruguay', true",
            "'Uzbekistan', true",
            "'Vanuatu', true",
            "'Venezuela', true",
            "'Viet Nam', true",
            "'Yemen', true",
            "'Zambia', true",
            "'Zimbabwe', true",
            "'aBpkFXMAGEAKMGdGMRUpxZMEUyPfMhDCLtUPxqnARSqBNBpUmmGbbRzVexhAvKtqYDiDJcSQRSUhYFPzuBbjPtdpgnNZTHBHmbuWUxkKmUbqbQTJzTZAXVinZmRNTnZD', true",  // 128 characters long

            // Invalid
            "'aBpkFXMAGEAKMGdGMRUpxZMEUyPfMhDCLtUPxqnARSqBNBpUmmGbbRzVexhAvKtqYDiDJcSQRSUhYFPzuBbjPtdpgnNZTHBHmbuWUxkKmUbqbQTJzTZAXVinZmRNTnZDw', false",  // 129 characters long
            "'Main@Street', false",         // invalid '@'
            "'/Victoria', false",           // leading slash
            "'1/2-4 Broadway@ Rd.', false", // mixed bad chars
            "'#Bayside', false",            // leading '#'
            "'!Hillside', false",           // leading '!'
            "'123 Main St.', false",        // starts with number
            "'*Mount Eden', false",         // '*' not allowed
            "'Wang$ton', false",             // '$' not allowed
            "'\uD83D\uDE01', false"         //emoji is not allowed
    })
    public void testCountryValidation(String country, boolean expectedValid) {
        boolean invalidCountry = addressValidator.isInvalidCountry(country, errored, model);
        Assertions.assertEquals(expectedValid, !invalidCountry, "Address validation failed for: " + country);
    }

    @ParameterizedTest
    @CsvSource({
            // Valid postcode test cases
            "'1234', true",                  // Only numbers
            "'123 456', true",              // Numbers
            "'AB12', true",                 // Letters and numbers
            "'A1 B2', true",                // Letters, numbers, and single space
            "'1A 2B', true",                // Mixed case, single space
            "'āēīōū123', true",               // Macron characters + numbers
            "'Tāmaki 2042', true",            // Māori macron + space + numbers
            "'Óbidos', true",                 // Accented character (Ó)
            "'2030924815387068154716707123314817020819885806995733008842656908', true",  // 64 characters long

            // Invalid postcode test cases
            "'20309248153870681547167071233148170208198858069957330088426569087', false",  // 65 characters long
            "'', false",                    // Empty postcode
            "'Zürich-8001', false",            // Accented characters and hyphen
            "'Müller-42', false",              // Umlaut letter + hyphen + number
            "'123$', false",               // Invalid symbol: $
            "'12@34', false",              // Invalid symbol: @
            "'AB#12', false",              // Invalid symbol: #
            "'A*B*C', false",              // Invalid symbol: *
            "'12 34 56', false",           // More than one space
            "'12  3456', false",           // More than one space
            "'A_B', false",                // Underscore
            "'AB12!', false",              // Exclamation mark
            "'(1234)', false",             // Brackets
            "'1234.', false",              // Period at the end
            "'12~34', false",              // Tilde
            "'Hello World!', false"  ,      // Space and punctuation
            "-, false",                      // hyphen is not allowed
            "'\uD83D\uDE01', false"         //emoji is not allowed
    })
    void testPostcodeValidation(String postcode, boolean expectedValid) {
        boolean invalidPostcode = addressValidator.isInvalidPostcode(postcode, errored, model);
        Assertions.assertEquals(expectedValid, !invalidPostcode, "Postcode validation failed for: " + postcode);
    }

    @Test
    void testIsInvalidAddress_oneParameterInvalid_returnError() {
        boolean errored = false;
        boolean invalidAddress = addressValidator.isInvalidAddress("", VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, errored, model);
    }

    @Test
    void testIsInvalidAddress_allParametersValid_returnNoError() {
        boolean errored = false;
        boolean invalidAddress = addressValidator.isInvalidAddress(VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, errored, model);
        Assertions.assertFalse(invalidAddress);
    }

    @Test
    void testIsInvalidAddress_allParametersEmpty_returnNoError() {
        boolean errored = false;
        boolean invalidAddress = addressValidator.isInvalidAddress("", "", "", "", "", errored, model);
        Assertions.assertFalse(invalidAddress);
    }

    @Test
    void testIsInvalidStreetAddress_noNumber_allowsAnything() {
        boolean errored = false;
        boolean result = addressValidator.isInvalidStreetAddress("!!!@@@", errored, model);
        Assertions.assertFalse(result);
        Assertions.assertNull(model.getAttribute("streetAddressError"));
    }

    @Test
    void testIsInvalidStreetAddress_withNumber_validCharacters() {
        boolean errored = false;
        boolean result = addressValidator.isInvalidStreetAddress("123 Main St.", errored, model);
        Assertions.assertFalse(result);
        Assertions.assertNull(model.getAttribute("streetAddressError"));
    }

    @Test
    void testIsInvalidStreetAddress_withNumber_invalidCharacters() {
        boolean errored = false;
        boolean result = addressValidator.isInvalidStreetAddress("123 Main St. @@@", errored, model);
        Assertions.assertTrue(result);
    }

    @Test
    void testIsInvalidStreetAddress_tooLong() {
        boolean errored = false;
        String longAddress = "123 " + "a".repeat(ValidationLimits.MAX_STREET_ADDRESS_LENGTH + 5);
        boolean result = addressValidator.isInvalidStreetAddress(longAddress, errored, model);
        Assertions.assertTrue(result);
    }

    @Test
    void testIsInvalidStreetAddress_emptyString_notAllowed() {
        boolean errored = false;
        boolean result = addressValidator.isInvalidStreetAddress("", errored, model);
        Assertions.assertTrue(result);
    }

    @Test
    void testIsInvalidPostcode_singleSpace_allowedAndNotTrimmed() {
        boolean errored = false;
        boolean result = addressValidator.isInvalidPostcode(" ", errored, model);
        Assertions.assertFalse(result);
    }

    @Test
    void testIsInvalidCountry_singleSpace_allowedAndNotTrimmed() {
        boolean errored = false;
        boolean result = addressValidator.isInvalidCountry(" ", errored, model);
        Assertions.assertFalse(result);
    }
}
