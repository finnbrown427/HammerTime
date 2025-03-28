package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RoomService {
    private final RoomRepository roomRepository;

    @Autowired
    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    /**
     * Converts a list of room names to a list of Room objects
     * @param rooms list of room names
     * @return list of Room objects
     */
    public List<Room> convertToRooms(List<String> rooms) {
        if (rooms == null || rooms.isEmpty()) {
            return new ArrayList<>();
        }
        List<Room> roomList = new ArrayList<>();
        for (String room : rooms) {
            Room newRoom = new Room();
            newRoom.setName(room);
            roomList.add(newRoom);
        }
        return(roomList);
    }

    /**
     * Sets the renovation record for a list of rooms
     * @param rooms list of rooms
     * @param renovationRecord renovation record to set
     */
    public void setRenovationRecords(List<Room> rooms, RenovationRecord renovationRecord) {
        if(rooms == null || rooms.isEmpty()) {
            return;
        }
        for (Room room : rooms) {
            room.setRenovationRecord(renovationRecord);
        }
    }

    /**
     * Saves a list of rooms to the database
     * @param rooms list of rooms
     */
    public void saveRoomList(List<Room> rooms) {
        roomRepository.saveAll(rooms);
    }

    /**
     * Saves a room to the database
     * @param room room to save
     */
    public void saveRoom(Room room) {
        roomRepository.save(room);
    }
}
