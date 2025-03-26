package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.RoomService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

@Import(RenovationRecordService.class)


public class RenovationRecordServiceTest {

    private static RenovationFormController renovationFormController;
    private static RenovationRecordService renovationRecordService;
    private static AccountService accountServiceSpy;
    private static RoomService roomService;

    private static final long accountId = 1L;

    private Account mockAccount;

    private static RenovationRecordRepository renovationRecordRepositorySpy;
    private static RoomRepository roomRepositorySpy;

    @BeforeAll
    static void initMockControllers() {
        accountServiceSpy = Mockito.mock(AccountService.class);
        roomService = Mockito.mock(RoomService.class);
        renovationFormController = new RenovationFormController(renovationRecordService, accountServiceSpy, roomService);
        renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
        roomRepositorySpy = Mockito.mock(RoomRepository.class);

        renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy, roomRepositorySpy);

    }

    @BeforeEach
    void setup() {
        // Mock account to associate fake account with record
        Mockito.reset(accountServiceSpy, roomService, renovationRecordRepositorySpy, roomRepositorySpy);  // Reset relevant mocks

        mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserAccount()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccount("test@example.com")).thenReturn(mockAccount);
    }


    @Test
    public void addRenovationRecordTest() {
        // mock (spy) setup \/
        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(renovationRecordRepositorySpy).save(Mockito.any(RenovationRecord.class));

        RenovationRecord renovationRecord = new RenovationRecord("Mansion", "It's completely empty", null, mockAccount);
        renovationRecord.setRooms(Collections.singletonList(new Room(renovationRecord)));
        roomService.saveRoomList(renovationRecord.getRooms());


        renovationRecordService.addRenovationRecord(renovationRecord);

        // get argument passed to formRepository.save() \/
        ArgumentCaptor<RenovationRecord> formResultCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(renovationRecordRepositorySpy).save(formResultCaptor.capture());

        // validate argument passed is as expected \/
        RenovationRecord capturedRenovationRecord = formResultCaptor.getValue();
        Assertions.assertNotNull(capturedRenovationRecord);
        assertEquals("Mansion", capturedRenovationRecord.getName());
        assertEquals("It's completely empty", capturedRenovationRecord.getRenovationDescription());


        // validate timestamp is set and is recent \/
        Assertions.assertNotNull(capturedRenovationRecord.getCreatedTimestamp());
        assertTrue(capturedRenovationRecord.getCreatedTimestamp().isAfter(LocalDateTime.now().minusSeconds(1)));
        assertTrue(capturedRenovationRecord.getCreatedTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
    }


    @Test
    public void testNonUniqueNameDifferentId_ReturnsTrue() {
        RenovationRecord existingRecord = new RenovationRecord("House", "Old description", null, mockAccount);
        List<RenovationRecord> existingRecords = Arrays.asList(existingRecord);

        Mockito.when(renovationRecordRepositorySpy.findByAccount(1L))
                .thenReturn(existingRecords);

        RenovationRecord newRecord = new RenovationRecord("House", "Newly built!", null, mockAccount);
        boolean result = renovationRecordService.checkRecordNameUniquenessWithinUser(1L, newRecord);

        Assertions.assertFalse(result);
        Mockito.verify(renovationRecordRepositorySpy).findByAccount(1L);
    }


    @Test
    public void checkNameUniquenessWithUniqueName() {
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(1L);

        // Mock response with a single renovation record for the user
        List<RenovationRecord> mockRenovationRecordResponse = Arrays.asList(
                new RenovationRecord("House", "What a lovely house!", null, mockAccount)
        );

        // When repository is called, return the list with one renovation record
        Mockito.when(renovationRecordRepositorySpy.findByAccount(1L))
                .thenReturn(mockRenovationRecordResponse);

        RenovationRecord renovationRecord = new RenovationRecord("New House", "A newly built house.", null, mockAccount);

        boolean uniqueness = renovationRecordService.checkRecordNameUniquenessWithinUser(1L, renovationRecord);

        // Assert that the name is unique
        Assertions.assertFalse(uniqueness);
        Mockito.verify(renovationRecordRepositorySpy).findByAccount(1L);
    }

    @Test
    public void testNonUniqueNameSameId_ReturnsTrue() {
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(1L);

        RenovationRecord existingRecord = new RenovationRecord("House", "Old description", null, mockAccount);
        existingRecord.setId(1L); // Set the same ID

        List<RenovationRecord> existingRecords = Arrays.asList(existingRecord);

        Mockito.when(renovationRecordRepositorySpy.findByAccount(1L))
                .thenReturn(existingRecords);

        RenovationRecord newRecord = new RenovationRecord("House", "Newly built!", null, mockAccount);
        newRecord.setId(2L); // Set a different ID

        boolean result = renovationRecordService.checkRecordNameUniquenessWithinUser(1L, newRecord);

        Assertions.assertTrue(result);
        Mockito.verify(renovationRecordRepositorySpy).findByAccount(1L);
    }


    @Test
    public void getRenovationRecordbyIDTest() {
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);

        RenovationRecord renovationRecord = new RenovationRecord("House", "What a lovely house!", null, mockAccount);
        Long renoID = 1L; // Set a valid ID
        renovationRecord.setId(renoID); // Manually set the ID

        Room room1 = new Room(renovationRecord);
        room1.setName("Living Room");
        Room room2 = new Room(renovationRecord);
        room2.setName("Bedroom");
        Room room3 = new Room(renovationRecord);
        room3.setName("Kitchen");

        List<Room> mockRooms = Arrays.asList(room1, room2, room3);

        Mockito.when(renovationRecordRepositorySpy.findById(renoID))
                .thenReturn(Optional.of(renovationRecord));

        RenovationRecord actualRenovationResult = renovationRecordService.getRenovationRecordById(renoID);

        assertEquals(renovationRecord, actualRenovationResult);
        Mockito.verify(renovationRecordRepositorySpy).findById(renoID);
    }

    @Test
    public void testDeleteRenovationRecordById_Success() {
        Long renovationRecordId = 1L;
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
        renovationRecord.setId(renovationRecordId);

        when(renovationRecordRepositorySpy.findById(renovationRecordId)).thenReturn(Optional.of(renovationRecord));
        when(renovationRecordRepositorySpy.existsById(renovationRecordId)).thenReturn(true);  // Mock existsById to return true


        renovationRecordService.deleteRenovationRecordById(renovationRecordId);

        verify(renovationRecordRepositorySpy).deleteById(renovationRecordId);
    }

    @Test
    public void testDeleteRenovationRecordById_NullId() {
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
    public void testDeleteRoomFromRenovationRecord() {
        Long roomId = 1L;
        Room room = new Room();
        room.setId(roomId);

        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", Arrays.asList(room), mockAccount);
        renovationRecord.setId(1L);

        when(roomRepositorySpy.findById(roomId)).thenReturn(Optional.of(room));

        renovationRecordService.deleteRoomFromRenovationRecord(roomId, renovationRecord);

        ArgumentCaptor<RenovationRecord> renovationRecordCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
        verify(renovationRecordRepositorySpy).save(renovationRecordCaptor.capture());
        RenovationRecord savedRenovationRecord = renovationRecordCaptor.getValue();

        assertFalse(savedRenovationRecord.getRooms().contains(room));
        verify(roomRepositorySpy).delete(room);
    }

    @Test
    public void testDeleteRoomFromRenovationRecord_RoomNotFound() {
        Long roomId = 1L;
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
        renovationRecord.setId(1L);

        when(roomRepositorySpy.findById(roomId)).thenReturn(Optional.empty());

        renovationRecordService.deleteRoomFromRenovationRecord(roomId, renovationRecord);

        verify(roomRepositorySpy, never()).delete(any(Room.class));
        verify(renovationRecordRepositorySpy, never()).save(any(RenovationRecord.class));
    }

    @Test
    public void testDeleteRoomFromRenovationRecord_RoomNotInRenovationRecord() {
        Long roomId = 1L;
        Room room = new Room();
        room.setId(roomId);

        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
        renovationRecord.setId(1L);

        when(roomRepositorySpy.findById(roomId)).thenReturn(Optional.of(room));

        renovationRecordService.deleteRoomFromRenovationRecord(roomId, renovationRecord);

        verify(roomRepositorySpy, never()).delete(any(Room.class));
        verify(renovationRecordRepositorySpy, never()).save(any(RenovationRecord.class));
    }

    @Test
    public void testGetRenovationRecord() {
        // Arrange
        long accountId = 1L;
        RenovationRecord record1 = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
        RenovationRecord record2 = new RenovationRecord("House2", "Description", new ArrayList<>(), mockAccount);
        List<RenovationRecord> expectedRecords = Arrays.asList(record1, record2);

        when(renovationRecordRepositorySpy.findByAccount(accountId)).thenReturn(expectedRecords);

        // Act
        List<RenovationRecord> actualRecords = renovationRecordService.getRenovationRecord(accountId);

        // Assert
        assertEquals(expectedRecords, actualRecords);
        verify(renovationRecordRepositorySpy).findByAccount(accountId);
    }

    @Test
    public void testSaveEdits() {
        RenovationRecord renovationRecord = new RenovationRecord("OldName", "OldDescription", new ArrayList<>(), mockAccount);
        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");
        List<Room> newRooms = Arrays.asList(room1, room2);

        renovationRecordService.saveEdits(renovationRecord, "NewName", "NewDescription", newRooms);

        assertEquals("NewName", renovationRecord.getName());
        assertEquals("NewDescription", renovationRecord.getRenovationDescription());
        assertEquals(newRooms, renovationRecord.getRooms());
        verify(renovationRecordRepositorySpy).save(renovationRecord);
    }

    @Test
    public void testSaveEdits_EmptyRooms() {
        RenovationRecord renovationRecord = new RenovationRecord("OldName", "OldDescription", new ArrayList<>(), mockAccount);
        List<Room> newRooms = new ArrayList<>();

        renovationRecordService.saveEdits(renovationRecord, "NewName", "NewDescription", newRooms);

        assertEquals("NewName", renovationRecord.getName());
        assertEquals("NewDescription", renovationRecord.getRenovationDescription());
        assertTrue(renovationRecord.getRooms().isEmpty());
        verify(renovationRecordRepositorySpy).save(renovationRecord);
    }

    @Test
    public void testSaveEdits_NullRooms() {
        RenovationRecord renovationRecord = new RenovationRecord("OldName", "OldDescription", new ArrayList<>(), mockAccount);

        renovationRecordService.saveEdits(renovationRecord, "NewName", "NewDescription", null);

        assertEquals("NewName", renovationRecord.getName());
        assertEquals("NewDescription", renovationRecord.getRenovationDescription());
        assertTrue(renovationRecord.getRooms().isEmpty());
        verify(renovationRecordRepositorySpy).save(renovationRecord);
    }



}