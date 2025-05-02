package nz.ac.canterbury.seng302.homehelper.unit.validation;
import nz.ac.canterbury.seng302.homehelper.validation.AddressValidator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class AddressValidationTest {


    @ParameterizedTest
    @CsvSource({
            // Valid test cases (successful addresses)
            "'123 Main St.', true",
            "'4B Elm Street', true",
            "'123 Māin St.', true",  // Macron example
            "'Zeppelinstrasse 4', true",
            "'12 Fatima Street', true",
            "'1-3 clyde Road', true",
            "'1/133 clyde road', true",
            "'12 Sir William Pickering Drive', true",
            "'1 clyde-road', true",
            "'PO Box 17999', true",
            "'4 st. james ave', true",

            // ChatGPT created these extra cases
            "'1 O’Connell Street', true",         // Unicode apostrophe
            "'123 Élysée Ave.', true",            // Accented letters
            "'PO Box 123', true",                 // Valid PO Box without symbols
            "'1-2/3-4 Complex Blvd', true",       // Compound unit/street number
            "'1/2-4 King St', true",              // Valid unit-street range
            "'1\tMain Street', false",            // Tab character
            "'1\nMain Street', false",            // Newline character
            "'1M@in Street', false",              // @ in middle
            "'1 Main Street?', false",            // Ends with ?
            "'1 Main Street!', false",            // Ends with !
            "'1 Main Street,', false",            // Ends with comma
            "'1  Main  Street', false",           // Double spaces
            "'One Main Street', false",           // Starts with word instead of number
            "'1 . Main Street', false",           // Space + dot after number
            "'1', false",                         // Just a number

            // Invalid test cases (unsuccessful addresses)
            "'123 Main! St.', false",
            "'Main@Street', false",
            "'Invalid#Address', false",
            "'123 Street^', false",
            "'123 Address$', false",
            "'-', false ",
            "' 1', false",
            "'1 main  street', false",
            "'                    1g', false",
            "'1 main st..', false",
            "'// 1 main street', false",
            "'1 // main street', false",
            "'1 main // street', false",
            "'1 main street //', false",
            "'.. 1 main street', false",
            "'1 .. main street', false",
            "'1 main..street', false",
            "'1 main .. street', false",
            "'-1 main street', false",
            "'1111111111111111', false",
            "'1--1 clyde road', false",
            "'1 clyde -- road', false",
            "'1 clyde--road', false",
            "'', false"

    })
    public void testAddressValidation(String address, boolean expectedValid) {
        // Run the validation test
        boolean isValid = AddressValidator.isValidStreetAddress(address);

        // Assert the result matches the expected validity
        Assertions.assertEquals(expectedValid, isValid, "Address validation failed for: " + address);
    }

}
