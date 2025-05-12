package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TagService {
    private final TagRepository tagRepository;

    @Autowired
    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public List<Tag> getAllTags() {
        return (List<Tag>) tagRepository.findAll();
    }

    public Optional<Tag> findTagById(Long id) {
        return tagRepository.findById(id);
    }

    public Tag saveTag(Tag tag) {
        return tagRepository.save(tag);
    }


    /**
     * returns either a new tag or an existing one depending on whether tagName exists
     * @param tagName name of tag to check
     * @return tag object
     */
    public Tag getTag(String tagName) {
        Tag foundTag = tagRepository.findByTagName(tagName);
        if (foundTag == null) {
            Tag tag = new Tag(tagName);
            return tagRepository.save(tag);
        } else {
            return foundTag;
        }
    }

    /**
     * If tag is not owned by any renovation records, remove it so it doesn't show up in autofill
     * @param tagId id of tag to check
     */
    public void checkTagIsOwned(int tagId) {
        Optional<Tag> potentialTag = findTagById((long) tagId);
        if (potentialTag.isPresent()) {
            Tag tag = potentialTag.get();
            if (tag.getRenovationRecords().isEmpty()) {
                tagRepository.delete(tag);
            }
        }
    }
}
