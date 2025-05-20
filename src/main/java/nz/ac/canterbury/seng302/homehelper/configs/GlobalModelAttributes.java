package nz.ac.canterbury.seng302.homehelper.configs;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
public class GlobalModelAttributes {

    private final TagService tagService;

    public GlobalModelAttributes(TagService tagService) {
        this.tagService = tagService;
    }

    /**
     * Any time a controller method is invoked, before it returns,
     * the result of this method will be added to the Model under
     * the name “allTagNames”.
     */
    @ModelAttribute("allTagNames")
    public List<String> populateAllTagNames() {
        return tagService.getAllTags().stream().map(Tag::getName).toList();
    }
}