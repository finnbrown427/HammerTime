package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service class for RenovationRecords, defined by the @link{Service} annotation.
 * This class links automatically with @link{RenovationRecordRepository}, see the @link{Autowired} annotation below
 *
 */
@Service
public class RenovationRecordService {
    private final RenovationRecordRepository renovationRecordRepository;
    private final RoomRepository roomRepository;
    private final TaskRepository taskRepository;

    @Autowired
    public RenovationRecordService(RenovationRecordRepository renovationRecordRepository, RoomRepository roomRepository, TaskRepository taskRepository) {
        this.renovationRecordRepository = renovationRecordRepository;
        this.roomRepository = roomRepository;
        this.taskRepository = taskRepository;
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
     * Deletes form entry from form ID
     *
     * @param id primary key of form
     */
    public void deleteRenovationRecordById(Long id) {
        if (id == null || !(renovationRecordRepository.existsById(id))) {
            throw new IllegalArgumentException("RenovationRecord with ID not found.");
        }
        RenovationRecord renovationRecord = getRenovationRecordById(id);
        if (!renovationRecord.getRooms().isEmpty()) {
            roomRepository.deleteAll(renovationRecord.getRooms());
        }
        if (! renovationRecord.getTasks().isEmpty()) {
            taskRepository.deleteAll(renovationRecord.getTasks());
        }
        renovationRecordRepository.deleteById(id);
    }

    /**
     * Checks whether a renovations name is already included in the database
     * @param UserId account to check names against
     * @param renovationRecord of the renovation
     * @return boolean true if name is not unique, false if it is unique
     */
    public boolean recordNameNotUniqueForThisUser(Long UserId, RenovationRecord renovationRecord) {
        List<RenovationRecord> renovationRecords = renovationRecordRepository
                .findByAccount(UserId);
        for (RenovationRecord renovationRecord1 : renovationRecords) {
            if (renovationRecord1.getName().equals(renovationRecord.getName()) && !Objects.equals(renovationRecord1.getId(), renovationRecord.getId())) {
                return true; // Name is not unique
            }
        }
        return false; // Name is unique
    }

    /**
     * Delete a room from a renovation record
     * @param roomId room id to be deleted
     * @param renovationRecord renovation record to delete the room from
     */
    public void deleteRoomFromRenovationRecord(Long roomId, RenovationRecord renovationRecord) {
        Optional<Room> roomOptional = roomRepository.findById(roomId);

        if (roomOptional.isPresent()) {
            Room room = roomOptional.get();

            // Check if the room is part of the renovation record
            if (renovationRecord.getRooms().contains(room)) {
                // Remove the room from the renovation record's collection
                List<Room> modifiableRooms = new ArrayList<>(renovationRecord.getRooms());
                modifiableRooms.removeIf(r -> r.getId().equals(roomId));
                renovationRecord.getRooms().clear();

                // re-add rooms
                // ToDO: This is a workaround, but room ids do change in the databse (should not behave like this)
                renovationRecord.getRooms().addAll(modifiableRooms);


                renovationRecordRepository.save(renovationRecord);

                // Delete the room
                roomRepository.delete(room);
            }
        }
    }

    /**
     * Save the edits made to a renovation record
     * @param renovationRecord renovation record to be edited
     * @param newName new name of the renovation record
     * @param newDescription new description of the renovation record
     * @param userEnteredRooms new rooms to be added to the renovation record
     */
    public RenovationRecord saveEdits(RenovationRecord renovationRecord, String newName, String newDescription, List<Room> userEnteredRooms)
    {
        renovationRecord.getRooms().clear();
        if (userEnteredRooms != null) {
            renovationRecord.getRooms().addAll(userEnteredRooms);
        }
        renovationRecord.setName(newName);
        renovationRecord.setRenovationDescription(newDescription);
        save(renovationRecord);
        return renovationRecord;
    }

    /**
     * Get all renovation records
     * @return all renovation records
     */
    public List<RenovationRecord> getAllRenovationRecords() {
        return renovationRecordRepository.findAll();
    }

}




