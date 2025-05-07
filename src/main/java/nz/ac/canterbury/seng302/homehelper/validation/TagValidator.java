package nz.ac.canterbury.seng302.homehelper.validation;

import org.springframework.ui.Model;

public class TagValidator {

    FormValidation formValidation = new FormValidation();

    /**
     * Tag validation
     * tag names must contain at least 2 characters
     *
     * @param tagName Tag name to be validated
     * @param model Model to pass information back through to the html
     * @return boolean
     */
    public boolean validateTag(String tagName, Model model) {
        boolean errored = false;

        if (!formValidation.correctTagRequirements(tagName)) {
            model.addAttribute("tagError", "Tags must contain letters");
            errored = true;
        }

        return errored;
    }
}
