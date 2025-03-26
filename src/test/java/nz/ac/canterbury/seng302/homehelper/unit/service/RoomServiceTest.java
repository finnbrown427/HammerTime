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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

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
        roomService = new RoomService(roomRepositorySpy);

    }

    @BeforeEach
    void setup() {
        Mockito.reset(roomRepositorySpy);


        mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserAccount()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccount("test@example.com")).thenReturn(mockAccount);
    }

    @Test
    public void convertToRooms_ValidValues()
    {
        RenovationRecord fakeRenovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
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
        RenovationRecord fakeRenovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
        fakeRenovationRecord.setId(1L);

        List<Room> actualRooms = roomService.convertToRooms(null);
        assertTrue(actualRooms.isEmpty());

    }

    @Test
    public void convertToRooms_NullList_ReturnsEmptyList()
    {
        RenovationRecord fakeRenovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
        fakeRenovationRecord.setId(1L);

        List<String> emptyRooms = new ArrayList<>();

        List<Room> actualRooms = roomService.convertToRooms(emptyRooms);
        assertTrue(actualRooms.isEmpty());
    }

    @Test
    public void convertToRooms_ListWithNullValues_ReturnsEmptyList()
    {
        RenovationRecord fakeRenovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
        fakeRenovationRecord.setId(1L);

        List<String> emptyRooms = new ArrayList<>();

        List<Room> actualRooms = roomService.convertToRooms(emptyRooms);
        assertTrue(actualRooms.isEmpty());
    }

    @Test
    public void setRenovationRecords_ValidRooms() {
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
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
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
        renovationRecord.setId(1L);

        List<Room> rooms = new ArrayList<>();

        roomService.setRenovationRecords(rooms, renovationRecord);

        assertTrue(rooms.isEmpty());
    }

    @Test
    public void setRenovationRecords_NullRooms() {
        RenovationRecord renovationRecord = new RenovationRecord("House", "Description", new ArrayList<>(), mockAccount);
        renovationRecord.setId(1L);

        roomService.setRenovationRecords(null, renovationRecord);

        // No exception should be thrown
    }




}
