package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.springframework.ui.Model;

/**
 * A Validation Class to validate Renovation Record names meet the expected validation criteria.
 * Names cannot be empty or already exist in the system.
 * They may only include letters, numbers, spaces, dots, hyphens and apostrophes
 */
public class RenovationNameValidator {

    RenovationRecordService renovationRecordService;


    /**
     * A Validation method to validate Renovation Record names meet the expected validation criteria.
     *  Names cannot be empty or already exist in the system.
     *  They may only include letters, numbers, spaces, dots, hyphens and apostrophes
     * @param renovationName the renovation record name we want to validate
     * @param model Model to pass error messages through to the user
     * @param isNewRecord If we are creating a new record, we need to check the name doesn't already exist
     * @param recordIsNotUnique Checks whether the user already has a record with this name
     * @return true if validity check pass
     */
    public boolean isValidRenovationName(String renovationName, Model model, boolean isNewRecord, boolean recordIsNotUnique, String originalName) {
        String name = renovationName;


        if (name == null || name.trim().isEmpty()) { //Check name isn't empty
            model.addAttribute("errorMessage", "Renovation record name cannot be empty");
            return true;
        }

        if (isNewRecord && recordIsNotUnique || !isNewRecord && recordIsNotUnique && !originalName.equals(renovationName)) {
            model.addAttribute("errorMessage", "Renovation names must be unique");
            return true;
        }

        String nameValidityRegex = "[\\p{L}\\d\\s'-]*$";
        if (!name.matches(nameValidityRegex)) { //Checks name against regular expression for character validation
            model.addAttribute("errorMessage", "Renovation record name must only include letters, " +
                    "numbers, spaces, dots, hyphens or apostrophes");
            return true;
        }
        return false;
    }
}
