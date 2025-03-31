package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RoomService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

public class RoomServiceTest {
    private static RoomRepository roomRepositorySpy;
    private static AccountService accountServiceSpy;
    private Account mockAccount;
    private static final long accountId = 1L;

    private static RoomService roomService;


    @BeforeAll
    static void initMockControllers() {
        roomRepositorySpy = Mockito.mock(RoomRepository.class);
        accountServiceSpy = Mockito.mock(AccountService.class);
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        roomService = new RoomService(roomRepositorySpy, taskRepositorySpy);

    }

    @BeforeEach
    void setup() {
        Mockito.reset(roomRepositorySpy);
        mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
    }

    @Test
    public void convertToRooms_ValidValues()
    {
        RenovationRecord fakeRenovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        fakeRenovationRecord.setId(1L);

        List<String> roomList = (Arrays.asList("Room1", "Room2", "Room3"));
        List<Room> convertedRooms = roomService.convertToRooms(roomList);

        for (Room room : convertedRooms) {
            room.setRenovationRecord(fakeRenovationRecord);
        }

        assertEquals(1L, convertedRooms.get(0).getRenovationRecordID());
        assertEquals(1L, convertedRooms.get(1).getRenovationRecordID());
        assertEquals(1L, convertedRooms.get(2).getRenovationRecordID());

        assertEquals(3, convertedRooms.size());
        assertEquals("Room1", convertedRooms.get(0).getName());
        assertEquals("Room2", convertedRooms.get(1).getName());
        assertEquals("Room3", convertedRooms.get(2).getName());

    }

    @Test
    public void convertToRooms_NullValues_ReturnsEmptyList()
    {
        RenovationRecord fakeRenovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        fakeRenovationRecord.setId(1L);

        List<Room> actualRooms = roomService.convertToRooms(null);
        assertTrue(actualRooms.isEmpty());

    }

    @Test
    public void convertToRooms_NullList_ReturnsEmptyList()
    {
        RenovationRecord fakeRenovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        fakeRenovationRecord.setId(1L);

        List<String> emptyRooms = new ArrayList<>();

        List<Room> actualRooms = roomService.convertToRooms(emptyRooms);
        assertTrue(actualRooms.isEmpty());
    }

    @Test
    public void convertToRooms_ListWithNullValues_ReturnsEmptyList()
    {
        RenovationRecord fakeRenovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        fakeRenovationRecord.setId(1L);

        List<String> emptyRooms = new ArrayList<>();

        List<Room> actualRooms = roomService.convertToRooms(emptyRooms);
        assertTrue(actualRooms.isEmpty());
    }

    @Test
    public void setRenovationRecords_ValidRooms() {
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        renovationRecord.setId(1L);

        Room room1 = new Room();
        Room room2 = new Room();
        List<Room> rooms = Arrays.asList(room1, room2);

        roomService.setRenovationRecords(rooms, renovationRecord);

        assertEquals(renovationRecord, room1.getRenovationRecord());
        assertEquals(renovationRecord, room2.getRenovationRecord());
    }

    @Test
    public void setRenovationRecords_EmptyRooms() {
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        renovationRecord.setId(1L);

        List<Room> rooms = new ArrayList<>();

        roomService.setRenovationRecords(rooms, renovationRecord);

        assertTrue(rooms.isEmpty());
    }

    @Test
    public void setRenovationRecords_NullRooms() {
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount, null);
        renovationRecord.setId(1L);

        roomService.setRenovationRecords(null, renovationRecord);

        // No exception should be thrown
        assertTrue(renovationRecord.getRooms().isEmpty());

    }

    @Test
    public void deleteRemovedRooms_EmptyList() {
        List<String> removedRoomIds = new ArrayList<>();
        roomService.deleteRemovedRooms(removedRoomIds);
        verify(roomRepositorySpy, never()).deleteById(anyLong());
    }

    @Test
    public void deleteRemovedRooms_NullList() {
        roomService.deleteRemovedRooms(null);
        verify(roomRepositorySpy, never()).deleteById(anyLong());
    }


    @Test
    public void deleteRemovedRooms_ValidIds() {
        List<String> removedRoomIds = Arrays.asList("1", "2", "3");

        Room mockRoom1 = Mockito.mock(Room.class);
        Room mockRoom2 = Mockito.mock(Room.class);
        Room mockRoom3 = Mockito.mock(Room.class);

        List<Task> emptyTaskList = new ArrayList<>();

        Mockito.when(mockRoom1.getTasks()).thenReturn(emptyTaskList);
        Mockito.when(mockRoom2.getTasks()).thenReturn(emptyTaskList);
        Mockito.when(mockRoom3.getTasks()).thenReturn(emptyTaskList);

        Mockito.when(roomRepositorySpy.findById(1L)).thenReturn(Optional.of(mockRoom1));
        Mockito.when(roomRepositorySpy.findById(2L)).thenReturn(Optional.of(mockRoom2));
        Mockito.when(roomRepositorySpy.findById(3L)).thenReturn(Optional.of(mockRoom3));

        roomService.deleteRemovedRooms(removedRoomIds);

        verify(roomRepositorySpy, times(1)).deleteById(1L);
        verify(roomRepositorySpy, times(1)).deleteById(2L);
        verify(roomRepositorySpy, times(1)).deleteById(3L);
    }

    @Test
    public void processRoomData_EmptyRoomData() {
        RenovationRecord renovationRecord = new RenovationRecord("test", "test", new ArrayList<>(), mockAccount, null);
        List<String> roomData = new ArrayList<>();
        List<String> removedRoomIds = new ArrayList<>();

        List<Room> result = roomService.processRoomData(roomData, renovationRecord, removedRoomIds);
        assertTrue(result.isEmpty());
    }

    @Test
    public void processRoomData_NullRoomData() {
        RenovationRecord renovationRecord = new RenovationRecord("test", "test", new ArrayList<>(), mockAccount, null);
        List<String> removedRoomIds = new ArrayList<>();

        List<Room> result = roomService.processRoomData(null, renovationRecord, removedRoomIds);
        assertTrue(result.isEmpty());
    }

    @Test
    public void processRoomData_ValidRoomData() {
        RenovationRecord renovationRecord = new RenovationRecord("test", "test", new ArrayList<>(), mockAccount, null);
        List<String> roomData = Arrays.asList("Living Room:null", "Bedroom:1");
        List<String> removedRoomIds = new ArrayList<>();

        Room existingRoom = new Room();
        existingRoom.setId(1L);
        existingRoom.setName("Bedroom");
        when(roomRepositorySpy.findById(1L)).thenReturn(Optional.of(existingRoom));

        List<Room> result = roomService.processRoomData(roomData, renovationRecord, removedRoomIds);

        assertEquals(2, result.size());
        assertEquals("Living Room", result.get(0).getName());
        assertEquals("Bedroom", result.get(1).getName());
        assertEquals(renovationRecord, result.get(0).getRenovationRecord());
        assertEquals(existingRoom, result.get(1));
    }

    @Test
    public void processRoomData_InvalidRoomId() {
        RenovationRecord renovationRecord = new RenovationRecord("test", "test", new ArrayList<>(), mockAccount, null);
        List<String> roomData = Arrays.asList("Living Room:null", "Bedroom:999");
        List<String> removedRoomIds = new ArrayList<>();

        when(roomRepositorySpy.findById(999L)).thenReturn(Optional.empty());

        List<Room> result = roomService.processRoomData(roomData, renovationRecord, removedRoomIds);

        assertEquals(1, result.size());
        assertEquals("Living Room", result.get(0).getName());
        assertEquals(renovationRecord, result.get(0).getRenovationRecord());
    }
}
