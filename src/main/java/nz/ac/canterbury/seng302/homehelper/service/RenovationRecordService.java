package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service class for FormResults, defined by the @link{Service} annotation.
 * This class links automatically with @link{RenovationRecordRepository}, see the @link{Autowired} annotation below
 *
 */
@Service
public class RenovationRecordService {
    private final RenovationRecordRepository renovationRecordRepository;
    private final RoomRepository roomRepository;

    @Autowired
    public RenovationRecordService(RenovationRecordRepository renovationRecordRepository, RoomRepository roomRepository) {
        this.renovationRecordRepository = renovationRecordRepository;
        this.roomRepository = roomRepository;
    }


    /**
     * Gets all FormResults from persistence
     *
     * @param id account_id associated with user
     * @return all FormResults currently saved in persistence
     */
    public List<RenovationRecord> getRenovationRecord(long id) {
        return renovationRecordRepository.findByAccount(id);
    }

    /**
     * Adds a renovationRecord to persistence
     * @param renovationRecord object to persist
     */
    public void addRenovationRecord(RenovationRecord renovationRecord) throws IllegalArgumentException {
        renovationRecord.setCreatedTimestamp(LocalDateTime.now());
        renovationRecordRepository.save(renovationRecord);
    }

    public void save(RenovationRecord renovationRecord) throws IllegalArgumentException {
        renovationRecordRepository.save(renovationRecord);
    }

    /**
     * calls the formRepo to find details of renovation record based on id. Throws error if ID not found
     *
     * @param id id of the reno form
     * @return data repo of form
     */
    public RenovationRecord getRenovationRecordById(Long id) {
        return renovationRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("RenovationRecord with ID " + id + " not found"));
    }

    /**
     * Updates a form for editing
     *
     * @param renovationRecord is the result to replace existing result
     * @author gho74
     */
    public void updateRenovationRecord(RenovationRecord renovationRecord) {
        if (renovationRecord.getId() == null) {
            throw new IllegalArgumentException("RenovationRecord with ID not found.");
        }
        renovationRecordRepository.update(renovationRecord.getRenovationDescription(), renovationRecord.getName(), renovationRecord.getId());
        roomRepository.saveAll(renovationRecord.getRooms());
    }

    /**
     * Deletes form entry from form ID
     *
     * @param id primary key of form
     * @author gho74
     */
    public void deleteRenovationRecordById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("RenovationRecord with ID not found.");
        }
        renovationRecordRepository.deleteById(id);
    }


    /**
     * Checks whether a renovations name is already included in the database
     * @param UserId account to check names against
     * @param renovationRecord of the renovation
     * @return boolean true if name is not unique, false if it is unique
     * @author gho74
     * @author fbr42
     */
    public boolean checkRecordNameUniquenessWithinUser(Long UserId, RenovationRecord renovationRecord) {
        List<RenovationRecord> renovationRecords = renovationRecordRepository
                .findByAccount(UserId);
        for (RenovationRecord renovationRecord1 : renovationRecords) {
            if (renovationRecord1.getName().equals(renovationRecord.getName()) && !Objects.equals(renovationRecord1.getId(), renovationRecord.getId())) {
                return true; // Name is not unique
            }
        }
        return false; // Name is unique
    }


    public void deleteRoomFromRenovationRecord(Long roomId, RenovationRecord renovationRecord) {
        Optional<Room> roomOptional = roomRepository.findById(roomId);

        if (roomOptional.isPresent()) {
            Room room = roomOptional.get();

            // Remove the room from the renovation record's collection
            renovationRecord.getRooms().removeIf(r -> r.getId().equals(roomId));
            renovationRecordRepository.save(renovationRecord);

            // Delete the room
            roomRepository.delete(room);
        }
    }


    public void saveEdits(RenovationRecord renovationRecord, String newName, String newDescription, List<Room> userEnteredRooms)
    {
        renovationRecord.getRooms().clear();
        renovationRecord.getRooms().addAll(userEnteredRooms);
        renovationRecord.setName(newName);
        renovationRecord.setRenovationDescription(newDescription);
        save(renovationRecord);
    }



}




