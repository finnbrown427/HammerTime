package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import org.springframework.ui.Model;

import java.util.List;

public class RenovationRoomValidator {


    public boolean isValidRoom(Model model, List<Room> rooms) {
        String roomValidityRegex = "[\\p{L}\\d\\s'-]*$";

        if (rooms == null) {
            return false;
        }
        for (Room room : rooms) {
            if (!room.getName().matches(roomValidityRegex)) {
                model.addAttribute("errorMessage", "Room names must only include letters, " +
                        "numbers, spaces, dots, hyphens or apostrophes");

                return true;
            }
        }
        return false;
    }
}
