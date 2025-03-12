package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for FormResults, defined by the @link{Service} annotation.
 * This class links automatically with @link{RenovationRecordRepository}, see the @link{Autowired} annotation below
 *
 */
@Service
public class RenovationRecordService {
    private final RenovationRecordRepository renovationRecordRepository;

    @Autowired
    public RenovationRecordService(RenovationRecordRepository renovationRecordRepository) {
        this.renovationRecordRepository = renovationRecordRepository;
    }


    /**
     * Gets all FormResults from persistence
     *
     * @param name string to search on name (partial matching)
     * @return all FormResults currently saved in persistence
     */
    public List<RenovationRecord> getFormResults(String name) {
        if (name == null || name.trim().isEmpty()) {
            return renovationRecordRepository.findAll();
        }
        return renovationRecordRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Adds a renovationRecord to persistence
     *
     * @param renovationRecord object to persist
     * @return the saved renovationRecord object
     */
    public RenovationRecord addFormResult(RenovationRecord renovationRecord) throws IllegalArgumentException {
        List<String> errors = new ArrayList<>();

//        if (renovationRecord.getName() == null || renovationRecord.getName().trim().isEmpty()) {
//            errors.add("Please provide a valid name.");
//        }
//        if (renovationRecord.getRenovationDescription() == null || renovationRecord.getRenovationDescription().trim().isEmpty()) {
//            errors.add("Please provide a valid language.");
//        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }

        renovationRecord.setCreatedTimestamp(LocalDateTime.now());
        return renovationRecordRepository.save(renovationRecord);
    }

    /**
     * calls the formRepo to find details of renovation record based on id. Throws error if ID not found
     *
     * @param id id of the reno form
     * @return data repo of form
     */
    public RenovationRecord getFormResultById(Long id) {
        return renovationRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("RenovationRecord with ID " + id + " not found"));
    }

    /**
     * Updates a form for editing
     *
     * @param renovationRecord is the result to replace existing result
     * @author gho74
     */
    public void updateFormResult(RenovationRecord renovationRecord) {
        if (renovationRecord.getId() == null) {
            throw new IllegalArgumentException("RenovationRecord with ID not found.");
        }
        renovationRecordRepository.save(renovationRecord);
    }

    /**
     * Deletes form entry from form ID
     *
     * @param id primary key of form
     * @author gho74
     */
    public void deleteFormResultByID(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("RenovationRecord with ID not found.");
        }
        renovationRecordRepository.deleteById(id);
    }


    /**
     * Checks whether a renovations name is already included in the database
     * @param name of the renovation
     * @return boolean uniqueness result
     * @author gho74
     * @author fbr42
     */
    public boolean checkNameUniqueness(String name) {
        List<RenovationRecord> formList = renovationRecordRepository.findByNameContainingIgnoreCase(name);
        for (RenovationRecord renovationRecord : formList) {
            if (renovationRecord.getName().equals(name)) {
                return false; // Name is not unique
            }
        }
        return true; // Name is unique
    }

}




