package nz.ac.canterbury.seng302.homehelper.validation;


public class TagValidator {

    FormValidation formValidation = new FormValidation();

    /**
     * Tag validation
     * tag names must contain at least 2 characters
     *
     * @param tagName Tag name to be validated
     * @return boolean
     */
    public boolean validateTag(String tagName) {
        boolean errored = false;

        if (!formValidation.correctTagRequirements(tagName)) {
            errored = true;
        }

        return errored;
    }
}
