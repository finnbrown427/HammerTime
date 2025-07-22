package nz.ac.canterbury.seng302.homehelper.validation;

import org.springframework.ui.Model;

public class StreamValidator {

    /**
     * Validates a stream title doesn't exceed 512 characters in length
     * @param streamTitle title of the stream to validate
     * @param model the model to pass error messages to
     * @return whether the title meets validation
     */
    public boolean isInvalidStreamTitle(String streamTitle, Model model) {
        if (streamTitle == null || streamTitle.trim().isEmpty()) {
            model.addAttribute("streamTitleError", "Stream title cannot be empty");
            model.addAttribute("streamTitleClass", "is-invalid");
            return true;
        }
        if (streamTitle.length() > ValidationLimits.MAX_STREAM_TITLE_LENGTH) {
            model.addAttribute("streamTitleError", "Stream title must not be longer than 256 characters");
            model.addAttribute("streamTitleClass", "is-invalid");
            return true;
        }
        return false;
    }

    /**
     * Validates a stream description doesn't exceed 512 characters in length
     * @param streamDescription description of the stream to validate
     * @param model the model to pass error messages to
     * @return whether the description meets validation
     */
    public boolean isInvalidStreamDescription(String streamDescription, Model model) {
        if (streamDescription == null || streamDescription.trim().isEmpty()) {
            model.addAttribute("streamDescriptionError", "Stream description cannot be empty");
            model.addAttribute("streamDescriptionClass", "is-invalid");
            return true;
        }
        if (streamDescription.length() > ValidationLimits.MAX_STREAM_DESCRIPTION_LENGTH) {
            model.addAttribute("streamDescriptionError", "Stream description must not be longer than 512 characters");
            model.addAttribute("streamDescriptionClass", "is-invalid");
            return true;
        }
        return false;
    }

    /**
     * Validates a stream genre is not empty
     * @param streamGenre genre of the stream to validate
     * @param model the model to pass error messages to
     * @return whether the genre meets validation
     */
    public boolean isInvalidStreamGenre(String streamGenre, Model model) {
        if (streamGenre == null || streamGenre.trim().isEmpty()) {
            model.addAttribute("streamGenreError", "You must select a genre");
            model.addAttribute("streamGenreClass", "is-invalid");
            return true;
        }
        return false;
    }

}
