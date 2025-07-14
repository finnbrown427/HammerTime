package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.RoomService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

@Import(RenovationRecordService.class)


public class RenovationRecordServiceTest {

    private static RenovationRecordService renovationRecordService;
    private static AccountService accountServiceSpy;
    private static RoomService roomService;

    private static final long accountId = 1L;

    private Account mockAccount;

    private static RenovationRecordRepository renovationRecordRepositorySpy;
    private static RoomRepository roomRepositorySpy;
    private static AccountRepository accountRepositorySpy;

    @BeforeAll
    static void initMockControllers() {
        accountServiceSpy = Mockito.mock(AccountService.class);
        roomService = Mockito.mock(RoomService.class);
        renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
        roomRepositorySpy = Mockito.mock(RoomRepository.class);
        accountRepositorySpy = Mockito.mock(AccountRepository.class);
        renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy, roomRepositorySpy, accountServiceSpy, accountRepositorySpy);

    }

    @BeforeEach
    void setup() {
        // Mock account to associate fake account with record
        Mockito.reset(accountServiceSpy, roomService, renovationRecordRepositorySpy, roomRepositorySpy);  // Reset relevant mocks

        mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
    }


    @Test
    public void testAddNewRecord_useAddRecordToMakeNewRecord_RecordIsCreated() {
        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(renovationRecordRepositorySpy).save(Mockito.any(RenovationRecord.class));

        RenovationRecord renovationRecord = new RenovationRecord("Mansion", "It's completely empty", null, mockAccount, null);
        renovationRecord.setRooms(Collections.singletonList(new Room(renovationRecord)));
        roomService.saveRoomList(renovationRecord.getRooms());


        renovationRecordService.addRenovationRecord(renovationRecord);

        ArgumentCaptor<RenovationRecord> formResultCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(renovationRecordRepositorySpy).save(formResultCaptor.capture());

        RenovationRecord capturedRenovationRecord = formResultCaptor.getValue();
        Assertions.assertNotNull(capturedRenovationRecord);
        assertEquals("Mansion", capturedRenovationRecord.getName());
        assertEquals("It's completely empty", capturedRenovationRecord.getRenovationDescription());


        Assertions.assertNotNull(capturedRenovationRecord.getCreatedTimestamp());
        assertTrue(capturedRenovationRecord.getCreatedTimestamp().isAfter(LocalDateTime.now().minusSeconds(1)));
        assertTrue(capturedRenovationRecord.getCreatedTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
    }


    @Test
    public void testNonUniqueName_DifferentId_ReturnsTrue() {
        RenovationRecord existingRecord = new RenovationRecord("House", "Old description", null, mockAccount, null);
        List<RenovationRecord> existingRecords = List.of(existingRecord);

        Mockito.when(renovationRecordRepositorySpy.findByAccount(1L))
                .thenReturn(existingRecords);

        RenovationRecord newRecord = new RenovationRecord("House", "Newly built!", null, mockAccount, null);
        boolean result = renovationRecordService.recordNameNotUniqueForThisUser(1L, newRecord);

        Assertions.assertFalse(result);
        Mockito.verify(renovationRecordRepositorySpy).findByAccount(1L);
    }


    @Test
    public void testNameUniqueness_checkNameUniqueness_NameIsUnique() {
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(1L);

        // Mock response with a single renovation record for the user
        List<RenovationRecord> mockRenovationRecordResponse = List.of(
                new RenovationRecord("House", "What a lovely house!", null, mockAccount, null)
        );

        // When repository is called, return the list with one renovation record
        Mockito.when(renovationRecordRepositorySpy.findByAccount(1L))
                .thenReturn(mockRenovationRecordResponse);

        RenovationRecord renovationRecord = new RenovationRecord("New House", "A newly built house.", null, mockAccount, null);

        boolean uniqueness = renovationRecordService.recordNameNotUniqueForThisUser(1L, renovationRecord);

        // Assert that the name is unique
        Assertions.assertFalse(uniqueness);
        Mockito.verify(renovationRecordRepositorySpy).findByAccount(1L);
    }

    @Test
    public void testNonUnique_nameSameId_ReturnsTrue() {
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(1L);

        RenovationRecord existingRecord = new RenovationRecord("House", "Old description", null, mockAccount, null);
        existingRecord.setId(1L); // Set the same ID

        List<RenovationRecord> existingRecords = List.of(existingRecord);

        Mockito.when(renovationRecordRepositorySpy.findByAccount(1L))
                .thenReturn(existingRecords);

        RenovationRecord newRecord = new RenovationRecord("House", "Newly built!", null, mockAccount, null);
        newRecord.setId(2L); // Set a different ID

        boolean result = renovationRecordService.recordNameNotUniqueForThisUser(1L, newRecord);

        Assertions.assertTrue(result);
        Mockito.verify(renovationRecordRepositorySpy).findByAccount(1L);
    }


    @Test
    public void testRenovationRecord_getRenovationRecordby_IDTest() {
        RenovationRecord renovationRecord = new RenovationRecord("House", "What a lovely house!", null, mockAccount, null);
        Long renoID = 1L; // Set a valid ID
        renovationRecord.setId(renoID); // Manually set the ID

        Room room1 = new Room(renovationRecord);
        room1.setName("Living Room");
        Room room2 = new Room(renovationRecord);
        room2.setName("Bedroom");
        Room room3 = new Room(renovationRecord);
        room3.setName("Kitchen");

        Mockito.when(renovationRecordRepositorySpy.findById(renoID))
                .thenReturn(Optional.of(renovationRecord));

        RenovationRecord actualRenovationResult = renovationRecordService.getRenovationRecordById(renoID);

        assertEquals(renovationRecord, actualRenovationResult);
        Mockito.verify(renovationRecordRepositorySpy).findById(renoID);
    }

    @Test
    public void testDelete_getRenovationRecordById_DeleteSuccess() {
        Long renovationRecordId = 1L;
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        renovationRecord.setId(renovationRecordId);

        when(renovationRecordRepositorySpy.findById(renovationRecordId)).thenReturn(Optional.of(renovationRecord));
        when(renovationRecordRepositorySpy.existsById(renovationRecordId)).thenReturn(true);  // Mock existsById to return true
        when(accountServiceSpy.getAccountById(renovationRecordId)).thenReturn(mockAccount);


        renovationRecordService.deleteRenovationRecordById(renovationRecordId);

        verify(renovationRecordRepositorySpy).deleteById(renovationRecordId);
    }

    @Test
    public void testDelete_getRenovationRecordById_NullId() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            renovationRecordService.deleteRenovationRecordById(null);
        });

        assertEquals("RenovationRecord with ID not found.", exception.getMessage());
        verify(renovationRecordRepositorySpy, never()).deleteById(anyLong());
    }

    @Test
    public void testDeleteRenovationRecordById_RecordNotFound() {
        Long renovationRecordId = 1L;

        when(renovationRecordRepositorySpy.findById(renovationRecordId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            renovationRecordService.deleteRenovationRecordById(renovationRecordId);
        });

        assertEquals("RenovationRecord with ID not found.", exception.getMessage());
        verify(renovationRecordRepositorySpy, never()).deleteById(anyLong());
    }


    @Test
    public void testDeleteRoomFromRenovationRecord_RoomNotFound() {
        Long roomId = 1L;
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        renovationRecord.setId(1L);

        when(roomRepositorySpy.findById(roomId)).thenReturn(Optional.empty());

        renovationRecordService.deleteRoomFromRenovationRecord(roomId, renovationRecord);

        verify(roomRepositorySpy, never()).delete(any(Room.class));
        verify(renovationRecordRepositorySpy, never()).save(any(RenovationRecord.class));
    }

    @Test
    public void testDeleteRoomFromRenovationRecord_Success() {
        Long roomId = 1L;
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        renovationRecord.setId(1L);

        Room room = new Room();
        room.setId(roomId);
        renovationRecord.getRooms().add(room);

        when(roomRepositorySpy.findById(roomId)).thenReturn(Optional.of(room));

        renovationRecordService.deleteRoomFromRenovationRecord(roomId, renovationRecord);

        assertFalse(renovationRecord.getRooms().contains(room));
        verify(roomRepositorySpy).delete(room);
        verify(renovationRecordRepositorySpy).save(renovationRecord);
    }

    @Test
    public void testDeleteRoomFromRenovationRecord_RoomNotInRenovationRecord() {
        Long roomId = 1L;
        Room room = new Room();
        room.setId(roomId);

        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        renovationRecord.setId(1L);

        when(roomRepositorySpy.findById(roomId)).thenReturn(Optional.of(room));

        renovationRecordService.deleteRoomFromRenovationRecord(roomId, renovationRecord);

        verify(roomRepositorySpy, never()).delete(any(Room.class));
        verify(renovationRecordRepositorySpy, never()).save(any(RenovationRecord.class));
    }

    @Test
    public void testGetRenovationRecord_CreateRenovationRecord_ReturnsCorrectRecord() {
        // Arrange
        long accountId = 1L;
        RenovationRecord record1 = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        RenovationRecord record2 = new RenovationRecord("House2", "Description", new ArrayList<>(), mockAccount, null);
        List<RenovationRecord> expectedRecords = Arrays.asList(record1, record2);

        when(renovationRecordRepositorySpy.findByAccount(accountId)).thenReturn(expectedRecords);

        // Act
        List<RenovationRecord> actualRecords = renovationRecordService.getRenovationRecord(accountId);

        // Assert
        assertEquals(expectedRecords, actualRecords);
        verify(renovationRecordRepositorySpy).findByAccount(accountId);
    }

    @Test
    public void testSaveEdits_MakeValidEdits_CorrectlyUpdatesRecord() {
        RenovationRecord renovationRecord = new RenovationRecord("OldName", "OldDescription", new ArrayList<>(), mockAccount, null);
        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");
        List<Room> newRooms = Arrays.asList(room1, room2);
        Address address = new Address("1 Tester st", "TestSuburb", "Testville", "Testland", "8011");

        renovationRecordService.saveEdits(renovationRecord, "NewName", "NewDescription", newRooms, address);

        assertEquals("NewName", renovationRecord.getName());
        assertEquals("NewDescription", renovationRecord.getRenovationDescription());
        assertEquals(newRooms, renovationRecord.getRooms());
        verify(renovationRecordRepositorySpy).save(renovationRecord);
    }

    @Test
    public void testSaveEdits_EmptyRooms_SavesEditsCorrectly() {
        RenovationRecord renovationRecord = new RenovationRecord("OldName", "OldDescription", new ArrayList<>(), mockAccount, null);
        List<Room> newRooms = new ArrayList<>();
        Address address = new Address("1 Tester st", "TestSuburb", "Testville", "Testland", "8011");
        renovationRecordService.saveEdits(renovationRecord, "NewName", "NewDescription", newRooms, address);

        assertEquals("NewName", renovationRecord.getName());
        assertEquals("NewDescription", renovationRecord.getRenovationDescription());
        assertTrue(renovationRecord.getRooms().isEmpty());
        verify(renovationRecordRepositorySpy).save(renovationRecord);
    }

    @Test
    public void testSaveEdits_NullRooms_SavesEditsWithoutRooms() {
        RenovationRecord renovationRecord = new RenovationRecord("OldName", "OldDescription", new ArrayList<>(), mockAccount, null);
        Address address = new Address("1 Tester st", "TestSuburb", "Testville", "Testland", "8011");
        renovationRecordService.saveEdits(renovationRecord, "NewName", "NewDescription", null, address);

        assertEquals("NewName", renovationRecord.getName());
        assertEquals("NewDescription", renovationRecord.getRenovationDescription());
        assertTrue(renovationRecord.getRooms().isEmpty());
        verify(renovationRecordRepositorySpy).save(renovationRecord);
    }

    @Test
    public void testRemoveTag_RenovationRecordHasTag_TagRemoved() {
        RenovationRecord renovationRecord = new RenovationRecord("TestRenoRecord", "OldDescription", new ArrayList<>(), mockAccount, null);
        Tag tag = new Tag("TestTag");
        tag.setId(1L);
        tag.addRenovationRecord(renovationRecord);
        renovationRecord.setTags(List.of(tag));

        renovationRecordService.removeTagFromRenovationRecord(renovationRecord, Math.toIntExact(tag.getId()));

        assertTrue(renovationRecord.getTags().isEmpty());
    }

    @Test
    public void testRemoveTag_RenovationRecordDoesNotHasTag_NoChange() {
        RenovationRecord renovationRecord = new RenovationRecord("TestRenoRecord", "OldDescription", new ArrayList<>(), mockAccount, null);
        Tag tag = new Tag("TestTag");
        tag.setId(1L);
        tag.addRenovationRecord(renovationRecord);
        renovationRecord.setTags(List.of(tag));

        int tagToRemove = 100000;

        renovationRecordService.removeTagFromRenovationRecord(renovationRecord, tagToRemove);

        assertEquals(1, renovationRecord.getTags().size());
    }

    @Test
    public void testAddTagToRenovationRecord_RenovationRecordHasTag_ReturnFalse() {
        Long renovationRecordId = 1L;
        RenovationRecord renovationRecord = new RenovationRecord("TestRenoRecord", "OldDescription", new ArrayList<>(), mockAccount, null);
        Tag tag = new Tag("TestTag");
        renovationRecord.setTags(List.of(tag));
        when(renovationRecordRepositorySpy.findById(renovationRecordId)).thenReturn(Optional.of(renovationRecord));

        boolean isAdded = renovationRecordService.addTagToRenovationRecord(renovationRecordId, tag);

        assertFalse(isAdded);
        assertEquals(1, renovationRecord.getTags().size());
    }

    @Test
    public void testAddTagToRenovationRecord_RenovationRecordDoesNotHaveTag_ReturnTrueAndTagAdded() {
        Long renovationRecordId = 1L;
        RenovationRecord renovationRecord = new RenovationRecord("TestRenoRecord", "OldDescription", new ArrayList<>(), mockAccount, null);
        Tag tag = new Tag("TestTag");

        when(renovationRecordRepositorySpy.findById(renovationRecordId)).thenReturn(Optional.of(renovationRecord));
        when(renovationRecordRepositorySpy.save(renovationRecord)).thenReturn(renovationRecord);

        boolean isAdded = renovationRecordService.addTagToRenovationRecord(renovationRecordId, tag);

        assertTrue(isAdded);
        assertEquals(1, renovationRecord.getTags().size());
    }

    @Test
    public void testSearchRenovationRecordsByQuery_RenovationsMatchQuery_ReturnsMatchingResults() {
        RenovationRecord record1 = new RenovationRecord("Bathroom Reno", "Tile and plumbing", new ArrayList<>(), mockAccount, null);
        RenovationRecord record2 = new RenovationRecord("Kitchen Reno", "New cabinets and tile", new ArrayList<>(), mockAccount, null);
        RenovationRecord record3 = new RenovationRecord("Garage", "Paint job", new ArrayList<>(), mockAccount, null);

        when(renovationRecordRepositorySpy.findByAccountIdAndQuery(accountId, "tile")).thenReturn(List.of(record1, record2));

        List<RenovationRecord> results = renovationRecordService.searchMyRenovationRecords(accountId, "tile");

        assertEquals(2, results.size());
        assertTrue(results.contains(record1));
        assertTrue(results.contains(record2));
        assertFalse(results.contains(record3));
    }

    @Test
    public void testSearchPublicRecordsByQuery_RenovationsMatchQuery_ReturnsMatchingResults() {
        RenovationRecord record1 = new RenovationRecord("Bathroom Reno", "Tile and plumbing", new ArrayList<>(), mockAccount, null);
        RenovationRecord record2 = new RenovationRecord("Kitchen Reno", "New cabinets and tile", new ArrayList<>(), mockAccount, null);
        RenovationRecord record3 = new RenovationRecord("Garage", "Paint job", new ArrayList<>(), mockAccount, null);

        record1.setIsPublic(true);
        record2.setIsPublic(true);
        record3.setIsPublic(true);

        when(renovationRecordRepositorySpy.findByPublicAndQuery("tile")).thenReturn(List.of(record1, record2));

        List<RenovationRecord> results = renovationRecordService.searchPublicRecords("tile");

        assertEquals(2, results.size());
        assertTrue(results.contains(record1));
        assertTrue(results.contains(record2));
        assertFalse(results.contains(record3));
    }

    @Test
    public void testSearchPublicRecordsByQuery_RenovationsDoNotMatchQuery_ReturnsNoResults() {
        RenovationRecord record1 = new RenovationRecord("Bathroom Reno", "Tile and plumbing", new ArrayList<>(), mockAccount, null);
        RenovationRecord record2 = new RenovationRecord("Kitchen Reno", "New cabinets and tile", new ArrayList<>(), mockAccount, null);
        RenovationRecord record3 = new RenovationRecord("Garage", "Paint job", new ArrayList<>(), mockAccount, null);

        record1.setIsPublic(true);
        record2.setIsPublic(true);
        record3.setIsPublic(true);

        when(renovationRecordRepositorySpy.findByPublicAndQuery("bad search query")).thenReturn(List.of());

        List<RenovationRecord> results = renovationRecordService.searchPublicRecords("tile");

        assertEquals(0, results.size());
        assertFalse(results.contains(record1));
        assertFalse(results.contains(record2));
        assertFalse(results.contains(record3));
    }

    @Test
    public void testSearchRecordsByQuery_QueryContainsEmojiCharactersAndRecordWithEmojisExists_ReturnsMatchingResults() {
        RenovationRecord record1 = new RenovationRecord("Bathroom Reno ❤\uFE0F", "Tile and plumbing", new ArrayList<>(), mockAccount, null);
        RenovationRecord record2 = new RenovationRecord("Kitchen Reno", "New cabinets and tile", new ArrayList<>(), mockAccount, null);
        RenovationRecord record3 = new RenovationRecord("Garage", "Paint job", new ArrayList<>(), mockAccount, null);

        record1.setIsPublic(true);
        record2.setIsPublic(true);
        record3.setIsPublic(true);

        when(renovationRecordRepositorySpy.findByAccountIdAndQuery(accountId, "❤\uFE0F")).thenReturn(List.of(record1));
        when(renovationRecordRepositorySpy.findByPublicAndQuery("❤\uFE0F")).thenReturn(List.of(record1));

        List<RenovationRecord> results = renovationRecordService.buildSearchResults(accountId, "❤\uFE0F", List.of());

        assertEquals(1, results.size());
        assertTrue(results.contains(record1));
        assertFalse(results.contains(record2));
        assertFalse(results.contains(record3));
    }

    @Test
    public void testSearchRecordsByQuery_QueryContainsEmojiCharactersAndNoRecordsWithEmojisExists_ReturnsNoResults() {
        RenovationRecord record1 = new RenovationRecord("Bathroom Reno", "Tile and plumbing", new ArrayList<>(), mockAccount, null);
        RenovationRecord record2 = new RenovationRecord("Kitchen Reno", "New cabinets and tile", new ArrayList<>(), mockAccount, null);
        RenovationRecord record3 = new RenovationRecord("Garage", "Paint job", new ArrayList<>(), mockAccount, null);

        record1.setIsPublic(true);
        record2.setIsPublic(true);
        record3.setIsPublic(true);

        when(renovationRecordRepositorySpy.findByAccountIdAndQuery(accountId, "❤\uFE0F")).thenReturn(List.of());
        when(renovationRecordRepositorySpy.findByPublicAndQuery("❤\uFE0F")).thenReturn(List.of());

        List<RenovationRecord> results = renovationRecordService.buildSearchResults(accountId, "❤\uFE0F", List.of());

        assertEquals(0, results.size());
        assertFalse(results.contains(record1));
        assertFalse(results.contains(record2));
        assertFalse(results.contains(record3));
    }

    @Test
    public void testSearchRecordsByQuery_QueryContainsAccentedCharacters_ReturnsOnlyMatchingResults() {
        RenovationRecord record1 = new RenovationRecord("Bathroom Rēno", "Tile and plumbing", new ArrayList<>(), mockAccount, null);
        RenovationRecord record2 = new RenovationRecord("Kitchen Rēno", "New cabinets and tile", new ArrayList<>(), mockAccount, null);
        RenovationRecord record3 = new RenovationRecord("Garage", "Paint job", new ArrayList<>(), mockAccount, null);

        record1.setIsPublic(true);
        record2.setIsPublic(true);
        record3.setIsPublic(true);

        when(renovationRecordRepositorySpy.findByAccountIdAndQuery(accountId, "ē")).thenReturn(List.of(record1, record2));
        when(renovationRecordRepositorySpy.findByPublicAndQuery("ē")).thenReturn(List.of(record1, record2));

        List<RenovationRecord> results = renovationRecordService.buildSearchResults(accountId, "ē", List.of());

        assertEquals(2, results.size());
        assertTrue(results.contains(record1));
        assertTrue(results.contains(record2));
        assertFalse(results.contains(record3));
    }

    @Test
    public void testSearchRecordsByQuery_QueryContainsAcuteAccentCharacters_ReturnsOnlyMatchingResults() {
        RenovationRecord record1 = new RenovationRecord("Bathróóm Reno", "Tile and plumbing", new ArrayList<>(), mockAccount, null);
        RenovationRecord record2 = new RenovationRecord("Kitchen Reno", "New cabinets and tile", new ArrayList<>(), mockAccount, null);
        RenovationRecord record3 = new RenovationRecord("Garage", "Paint job", new ArrayList<>(), mockAccount, null);

        record1.setIsPublic(true);
        record2.setIsPublic(true);
        record3.setIsPublic(true);

        when(renovationRecordRepositorySpy.findByAccountIdAndQuery(accountId, "ó")).thenReturn(List.of(record1));
        when(renovationRecordRepositorySpy.findByPublicAndQuery("ó")).thenReturn(List.of(record1));

        List<RenovationRecord> results = renovationRecordService.buildSearchResults(accountId, "ó", List.of());

        assertEquals(1, results.size());
        assertTrue(results.contains(record1));
        assertFalse(results.contains(record2));
        assertFalse(results.contains(record3));
    }

}