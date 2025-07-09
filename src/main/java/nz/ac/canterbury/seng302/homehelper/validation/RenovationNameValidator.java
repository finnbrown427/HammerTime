package nz.ac.canterbury.seng302.homehelper.validation;

import org.springframework.ui.Model;

/**
 * A Validation Class to validate Renovation Record names meet the expected validation criteria.
 * Names cannot be empty or already exist in the system.
 * They may only include letters, numbers, spaces, dots, hyphens and apostrophes
 */
public class RenovationNameValidator {

    /**
     * A Validation method to validate Renovation Record names meet the expected validation criteria.
     * Names cannot be empty or already exist in the system.
     * They may only include letters, numbers, spaces, dots, hyphens and apostrophes
     *
     * @param renovationName    the renovation record name we want to validate
     * @param model             Model to pass error messages through to the user
     * @param isNewRecord       If we are creating a new record, we need to check the name doesn't already exist
     * @param recordIsNotUnique Checks whether the user already has a record with this name
     * @param originalName    The original name of the record, used to check if the name has changed
     * @param isTask          If we are creating a task, we need to check the name doesn't already exist
     * @return true if validity check pass
     */
    public boolean isValidRenovationName(String renovationName, Model model, boolean isNewRecord, boolean recordIsNotUnique, String originalName, boolean isTask) {

        //Check name isn't empty
        if (renovationName == null || renovationName.trim().isEmpty()) {
            if (isTask) {
                model.addAttribute("nameError", "Task name cannot be empty and must only include letters, numbers, " +
                        "spaces, dots, hyphens or apostrophes");
                model.addAttribute("nameClass", "is-invalid");
                return true;
            }
            model.addAttribute("nameError", "Renovation record name cannot be empty");
            model.addAttribute("nameClass", "is-invalid");
            return true;
        }

        if (renovationName.length() > ValidationLimits.MAX_TASK_NAME_LENGTH) {
            model.addAttribute("nameError", "Name cannot exceed 256 characters");
            model.addAttribute("nameClass", "is-invalid");
            return true;
        }

        if (isNewRecord && recordIsNotUnique || !isNewRecord && recordIsNotUnique && !originalName.equals(renovationName)) {
            model.addAttribute("nameError", "Renovation names must be unique");
            model.addAttribute("nameClass", "is-invalid");
            return true;
        }

        String nameValidityRegex = "[\\p{L}\\d\\s'.-]*$";
        if (!renovationName.matches(nameValidityRegex)) {//Checks name against regular expression for character validation
            if (isTask) {
                model.addAttribute("nameError", "Task name cannot be empty and must only include letters, numbers, " +
                        "spaces, dots, hyphens or apostrophes");
                model.addAttribute("nameClass", "is-invalid");
                return true;
            }
            model.addAttribute("nameError", "Renovation record name must only include letters, " +
                    "numbers, spaces, dots, hyphens or apostrophes");
            model.addAttribute("nameClass", "is-invalid");
            return true;
        }
        return false;
    }
}
