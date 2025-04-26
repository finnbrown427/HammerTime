package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Room;
import org.springframework.ui.Model;

import java.util.List;

public class RenovationRoomValidator {


    /**
     * Returns if rooms don't match the valid name regex
     * @param model to pass error messages through to the html
     * @param rooms strings of rooms when a user edits or creates a renovation record
     * @return true if a room is invalid
     */
    public boolean isInvalidRoom(Model model, List<Room> rooms) {
        String roomValidityRegex = "[\\p{L}\\d\\s'-]*$";

        if (rooms == null) {
            return false;
        }
        for (Room room : rooms) {
            if (!room.getName().matches(roomValidityRegex)) {
                model.addAttribute("previousRoomName", room.getName());
                model.addAttribute("roomError", "Renovation record room names must only include letters, " +
                        "numbers, spaces, dots, hyphens or apostrophes");
                model.addAttribute("roomClass", "is-invalid");

                return true;
            }
        }
        return false;
    }

    public boolean checkFloatingRoomName(Model model, String floatingRoomName) {
        String roomValidityRegex = "[\\p{L}\\d\\s'-]*$";
        if (!floatingRoomName.matches(roomValidityRegex)) {
            model.addAttribute("roomError", "Renovation record room names must only include letters, " +
                    "numbers, spaces, dots, hyphens or apostrophes");
            model.addAttribute("roomClass", "is-invalid");
            return true;
        }
        return false;
    }
}
