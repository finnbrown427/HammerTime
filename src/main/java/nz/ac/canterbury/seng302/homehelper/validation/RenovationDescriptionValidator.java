package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.springframework.ui.Model;

/**
 * Validates a description entered for a Renovation record
 */
public class RenovationDescriptionValidator {


    /**
     * Validates a renovation description doesn't exceed 512 characters in length.
     * @param description the renovation record description we want to check
     * @param model the model to pass error messages through to the front end
     * @return whether the description meets validation
     */
    public boolean isValidDescription (String description, Model model) {
        String renovationDescription = description.trim();
        if (renovationDescription.length() > 512) { //Check if renovation description is longer than character limit then errors
            model.addAttribute("errorMessage", "Renovation record description must be 512 characters or less");
            return true;
        }
        return false;
    }
}
