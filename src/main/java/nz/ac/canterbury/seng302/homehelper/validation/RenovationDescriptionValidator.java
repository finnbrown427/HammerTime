package nz.ac.canterbury.seng302.homehelper.validation;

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
    public boolean isInvalidRenovationDescription(String description, Model model) {
        //Check name isn't empty
        if (description == null || description.trim().isEmpty()) {
            model.addAttribute("descriptionError", "Renovation record description cannot be empty");
            model.addAttribute("descriptionClass", "is-invalid");
            return true;
        }

        if (description.length() > ValidationLimits.MAX_DESCRIPTION_LENGTH) { //Check if renovation description is longer than character limit then errors
            model.addAttribute("descriptionError", "Renovation record description must be 512 characters or less");
            model.addAttribute("descriptionClass", "is-invalid");
            return true;
        }
        return false;
    }

    /**
     * Checks the description entered for a task isn't empty or longer than 512 characters.
     * @param description the description string entered by the user in the create new task or edit task forms
     * @param model used to send feedback to the user about error messages
     * @return true if validation fails
     */
    public boolean isInvalidTaskDescription(String description, Model model) {
        if (description == null || description.isBlank() || description.isEmpty()) {
            model.addAttribute("descriptionError", "Task description cannot be empty.");
            model.addAttribute("descriptionClass", "is-invalid");
            return true;
        }
        if (description.length() > ValidationLimits.MAX_DESCRIPTION_LENGTH) {
            model.addAttribute("descriptionError", "Task description must be 512 characters or less");
            model.addAttribute("descriptionClass", "is-invalid");
            return true;
        }
        return false;
    }
}
