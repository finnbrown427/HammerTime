package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Service class for RenovationRecords, defined by the @link{Service} annotation.
 * This class links automatically with @link{RenovationRecordRepository}, see the @link{Autowired} annotation below
 *
 */
@Service
public class RenovationRecordService {
    private final RenovationRecordRepository renovationRecordRepository;
    private final RoomRepository roomRepository;
    private final AccountService accountService;
    private final AccountRepository accountRepository;
    Logger logger = LoggerFactory.getLogger(RenovationRecordService.class);

    @Autowired
    public RenovationRecordService(RenovationRecordRepository renovationRecordRepository, RoomRepository roomRepository, AccountService accountService, AccountRepository accountRepository) {
        this.renovationRecordRepository = renovationRecordRepository;
        this.roomRepository = roomRepository;
        this.accountService = accountService;
        this.accountRepository = accountRepository;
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
     * Adds a renovationRecord to persistence, adds a timestamp for creation time
     *
     * @param renovationRecord object to persist
     * @return the id of the newly saved record
     */
    public long addRenovationRecord(RenovationRecord renovationRecord) {
        renovationRecord.setCreatedTimestamp(LocalDateTime.now());
        return renovationRecordRepository.save(renovationRecord).getId();
    }

    /**
     * Saves a renovation record to Repository (does not set new timestamp)
     * @param renovationRecord object to save
     */
    public void save(RenovationRecord renovationRecord) {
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
     * Ensures the Renovation record is removed from the account first and then deletes the renovation record from the repository
     *
     * @param renovationId renovationId
     */
    @Transactional
    public void deleteRenovationRecordById(Long renovationId) {

        if (renovationId == null || !(renovationRecordRepository.existsById(renovationId))) {
            throw new IllegalArgumentException("RenovationRecord with ID not found.");
        }
        RenovationRecord renovationRecord = getRenovationRecordById(renovationId);

        // get the account the renovation record belongs to
        Account account = accountService.getAccountById(renovationRecord.getAccount().getId());
        List<RenovationRecord> renoRecs = account.getRenovationRecords();

        // remove this renovation record from the account, update the account and save
        renoRecs.remove(renovationRecord);
        account.setRenovationRecords(renoRecs);
        accountRepository.save(account);

        // now we can safely remove the renovation record
        renovationRecordRepository.deleteById(renovationId);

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
            if (renovationRecord1.getName().toLowerCase().equals(renovationRecord.getName().toLowerCase()) && !Objects.equals(renovationRecord1.getId(), renovationRecord.getId())) {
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
     * Delete address from a renovation record
     * @param renovationRecord renovation record to delete the address from
     */
    public void deleteAddressFromRenovationRecord(RenovationRecord renovationRecord) {
        renovationRecord.setAddress(null);
        renovationRecordRepository.save(renovationRecord);
    }

    /**
     * Save the edits made to a renovation record
     * @param renovationRecord renovation record to be edited
     * @param newName new name of the renovation record
     * @param newDescription new description of the renovation record
     * @param userEnteredRooms new rooms to be added to the renovation record
     * @param address updated address object to be saved
     */
    public void saveEdits(RenovationRecord renovationRecord, String newName, String newDescription, List<Room> userEnteredRooms, Address address)
    {
        renovationRecord.getRooms().clear();
        if (userEnteredRooms != null) {
            renovationRecord.getRooms().addAll(userEnteredRooms);
        }
        renovationRecord.setName(newName);
        renovationRecord.setRenovationDescription(newDescription);
        renovationRecord.setAddress(address);
        save(renovationRecord);
    }

    /**
     * Get all renovation records
     * @return all renovation records
     */
    public List<RenovationRecord> getAllRenovationRecords() {
        return renovationRecordRepository.findAll();
    }

    /**
     * Removes a tag from an existing renovation record if it is currently part of that renovation record
     * @param renovationRecord existing renovation record
     * @param tagId id of tag to remove
     */
    public void removeTagFromRenovationRecord(RenovationRecord renovationRecord, int tagId) {
        List<Tag> tagList = new ArrayList<>(renovationRecord.getTags());
        tagList.removeIf(tag -> tag.getId() == tagId);
        renovationRecord.setTags(tagList);
        renovationRecordRepository.save(renovationRecord);
    }

    /**
     * Get all my renovation records that's name and/or description match the search query.
     * @return list of my renovation records matching search
     */
    public List<RenovationRecord> searchMyRenovationRecords(Long accountId, String query) {
        return renovationRecordRepository.findByAccountIdAndQuery(accountId, query);
    }

    /**
     * Get all my renovation records that's name and/or description match the search query, paginated.
     * @param accountId the account ID to search under
     * @param query search query
     * @param pageable pagination information
     * @return page of my renovation records matching search
     */
    public Page<RenovationRecord> searchMyRenovationRecords(Long accountId, String query, Pageable pageable) {
        return renovationRecordRepository.findByAccountIdAndQuery(accountId, query, pageable);
    }

    /**
     * Get all public renovation records that's name and/or description matches the search query provided.
     * @param query query to look for
     * @return A list of public renovation records matching search
     */
    public List<RenovationRecord> searchPublicRecords(String query) {
        return renovationRecordRepository.findByPublicAndQuery(query);
    }

    /**
     * Get all public renovation records that's name and/or description matches the search query, paginated.
     * @param query query to look for
     * @param pageable pagination information
     * @return A page of public renovation records matching search
     */
    public Page<RenovationRecord> searchPublicRecords(String query, Pageable pageable) {
        return renovationRecordRepository.findByPublicAndQuery(query, pageable);
    }

    public List<RenovationRecord> searchMyRenovationRecordsByTag(Long accountId, String tagQuery) {
        return renovationRecordRepository.findByAccountIdAndTagQuery(accountId, tagQuery);
    }

    public List<RenovationRecord> searchPublicRecordsByTag(String tagQuery) {
        return renovationRecordRepository.findByPublicAndTagQuery(tagQuery);
    }

    /**
     * adds the given tag to the renovation record identified by renovationId
     * if it is not already part of the record
     * @param renovationId id of record to add
     * @param tag tag to add
     * @return boolean of whether tag was saved
     */
    public boolean addTagToRenovationRecord (Long renovationId, Tag tag) {
        RenovationRecord renovationRecord = getRenovationRecordById(renovationId);
        if (!renovationRecord.getTags().contains(tag)) {
            renovationRecord.addTag(tag);
            renovationRecordRepository.save(renovationRecord);
            return true;
        }
        return false;
    }

    /**
     * Get all public renovation records
     * @return all public renovation records
     */
    public List<RenovationRecord> getAllPublicRenovationRecords() {
        return getAllPublicRenovationRecords(PageRequest.of(0, Integer.MAX_VALUE)).getContent();
    }


    /**
     * Get all public renovation records, overload of method to allow for pagination
     * @return all public renovation records (uses pageable type list for pagination)
     */
    public Page<RenovationRecord> getAllPublicRenovationRecords(Pageable pageable) {
        return renovationRecordRepository.findByIsPublicTrueOrderByCreatedTimestampDesc(pageable);
    }

    /**
     * Get all public renovation records by a specific account
     * @param accountId the account ID to search under
     * @return all public renovation records for the account (uses pageable type list for pagination)
     */
    public List<RenovationRecord> getPublicRecordsByAccountId(Long accountId) {
        return renovationRecordRepository.findByAccount(accountId).stream()
                .filter(RenovationRecord::getIsPublic)
                .toList();
    }

    /**
     * Get all user owned records and public renovation records (with no overlap)
     * @return all public renovation records (uses pageable type list for pagination)
     */
    public Page<RenovationRecord> getOwnedAndPublicRecords(Long accountId, Pageable pageable, String query) {
        return(renovationRecordRepository.findAllOwnedOrPublicRecords(accountId,pageable));
    }

    /**
     * Count the number of renovation records for a given account and isPublic status
     * @param account the account to count renovation records for
     * @param isPublic the isPublic status to filter by
     * @return the count of renovation records
     */
    public long countByAccountAndIsPublic(Account account, boolean isPublic) {
        return renovationRecordRepository.countByAccountAndIsPublic(account, isPublic);
    }

    /**
     * Get all user owned records and public renovation records (with no overlap)
     * @param accountId the account ID to search under
     * @param query search query
     * @param requiredTags tags to filter by
     * @return all public renovation records (uses pageable type list for pagination)
     */
    public List<RenovationRecord> buildSearchResults(Long accountId, String query, List<String> requiredTags) {

        Set<RenovationRecord> allMatchingRecords = new LinkedHashSet<>();
        allMatchingRecords.addAll(searchMyRenovationRecords(accountId, query));
        allMatchingRecords.addAll(searchPublicRecords(query));

        Set<RenovationRecord> filteredRecordsByTags = new LinkedHashSet<>();

        if (requiredTags != null && !requiredTags.isEmpty()) {
            for (RenovationRecord renovationRecord : allMatchingRecords) {
                List<String> recordTagNames = renovationRecord.getTags().stream()
                        .map(Tag::getName)
                        .toList();

                if (new HashSet<>(recordTagNames).containsAll(requiredTags)) {
                    filteredRecordsByTags.add(renovationRecord);
                }
            }
            return new ArrayList<>(filteredRecordsByTags);
        } else {
            return new ArrayList<>(allMatchingRecords);
        }
    }



}




