package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoomService {
    private final RoomRepository roomRepository;
    private final TaskRepository taskRepository;

    @Autowired
    public RoomService(RoomRepository roomRepository, TaskRepository taskRepository) {
        this.roomRepository = roomRepository;
        this.taskRepository = taskRepository;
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
        if (rooms == null || rooms.isEmpty()) {
            return;
        }
        roomRepository.saveAll(rooms);
    }

    /**
     * Filter function to find all the room objects in one list that match the name strings from another.
     * Used when a renovation task is created and the input from the html only provides a list of room strings but we need to save and update the real objects
     * @param rooms room objects
     * @param roomNames name strings
     * @return a list of room objects that have matching names in the rooms list.
     */
    public List<Room> filterRoomsByNames(List<Room> rooms, List<String> roomNames) {
        return rooms.stream()
                .filter(room -> roomNames.contains(room.getName()))
                .collect(Collectors.toList());
    }

    /**
     * Saves a room to the database
     * @param room room to save
     */
    public void saveRoom(Room room) {
        roomRepository.save(room);
    }

    /**
     * Gets a room by its id
     * @param id id of the room
     * @return room with the given id if it exists
     */
    public Optional<Room> getRoomById(Long id) {
        return roomRepository.findById(id);
    }

    /**
     * Deletes a room by its id
     * @param id id of the room to delete
     */
    public void deleteRoomById(Long id) {
        roomRepository.deleteById(id);
    }

    /**
     * Deletes a list of rooms by their ids
     * ChatGPT helped turn the function into a transactional method so that the task table is loaded correctly
     * @param removedRoomIds list of room ids to delete
     */
    @Transactional
    public void deleteRemovedRooms(List<String> removedRoomIds) {
        if (removedRoomIds == null || removedRoomIds.isEmpty()) {
            return;
        }

        // Step 1: Convert room ID strings to Longs and fetch all rooms
        List<Long> roomIds = removedRoomIds.stream()
                .map(Long::parseLong)
                .collect(Collectors.toList());

        List<Room> roomsToDelete = (List<Room>) roomRepository.findAllById(roomIds);

        // Step 2: Collect all affected tasks
        Set<Task> affectedTasks = new HashSet<>();
        for (Room room : roomsToDelete) {
            Hibernate.initialize(room.getTasks());
            affectedTasks.addAll(room.getTasks());
        }

        // Step 3: Remove room references from tasks
        for (Task task : affectedTasks) {
            Hibernate.initialize(task.getRooms());
            task.getRooms().removeIf(room -> roomIds.contains(room.getId()));
            taskRepository.save(task);
        }

        // Step 4: Delete the rooms in a batch
        roomRepository.deleteAll(roomsToDelete);
    }

    /**
     * Processes room data and returns a list of rooms
     * @param roomData list of room data
     * @param renovationRecord renovation record to set
     * @param removedRoomIds list of room ids to remove
     * @return list of rooms
     */
    public List<Room> processRoomData(List<String> roomData, RenovationRecord renovationRecord, List<String> removedRoomIds) {
        List<Room> updatedRooms = new ArrayList<>();
        if (roomData == null || roomData.isEmpty()) {
            return updatedRooms;
        }

        for (String roomEntry : roomData) {
            String[] roomParts = roomEntry.split(":"); // Expecting "roomName:id" format
            String roomName = roomParts[0].trim();
            Long roomId = (roomParts.length > 1 && !roomParts[1].equals("null")) ? Long.parseLong(roomParts[1]) : null;

            if (roomId != null) {
                getRoomById(roomId).ifPresent(updatedRooms::add);
            } else {
                Room newRoom = new Room();
                newRoom.setName(roomName);
                newRoom.setRenovationRecord(renovationRecord);
//                saveRoom(newRoom);
                updatedRooms.add(newRoom);
            }
        }

        return updatedRooms;
    }

    /**
     * Gets a list of rooms by their ids
     * @param roomIds list of room ids
     * @return list of rooms with the given ids
     */
    public List<Room> getRoomsByIds(List<Long> roomIds) {
        List<Room> rooms = new ArrayList<>();
        for (Long roomId : roomIds) {
            Optional<Room> room = getRoomById(roomId);
            room.ifPresent(rooms::add);
        }
        return rooms;
    }
}
