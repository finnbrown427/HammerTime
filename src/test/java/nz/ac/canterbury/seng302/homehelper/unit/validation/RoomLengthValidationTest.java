package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RoomLengthValidationTest {

    @Mock
    RenovationRecordService renovationRecordService;
    @Mock
    AccountService accountService;
    @Mock
    RoomService roomService;
    @Mock
    TaskService taskService;
    @Mock
    AddressService addressService;
    @Mock
    EmailService emailService;

    private RenovationFormController controller;

    @BeforeEach
    void setUp() {
        controller = new RenovationFormController(
                renovationRecordService,
                accountService,
                roomService,
                taskService,
                addressService,
                emailService
        );
    }

    @Test
    void TestNameTooLong_nameGreaterThenMaxLengthBy1_ControllerGivesError() {
        String tooLong = "a".repeat(ValidationLimits.MAX_ROOM_LENGTH + 1);

        ResponseEntity<String> resp = controller.roomErrorCreate(tooLong);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        assertEquals(
                "Renovation record room names cannot exceed 256 characters.",
                resp.getBody()
        );
    }

    @Test
    void TestNameTooLong_nameGreaterThenMaxLengthBy1000_ControllerGivesError() {
        String tooLong = "a".repeat(ValidationLimits.MAX_ROOM_LENGTH + 1000);

        ResponseEntity<String> resp = controller.roomErrorCreate(tooLong);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        assertEquals(
                "Renovation record room names cannot exceed 256 characters.",
                resp.getBody()
        );
    }

    @Test
    void whenNameHasBadChars_thenBadRequestWithCharsMessage() {
        String invalid = "Kitchen!@#";

        ResponseEntity<String> resp = controller.roomErrorCreate(invalid);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        assertEquals(
                "Renovation record room names must only include letters, numbers, spaces, dots, hyphens, or apostrophes.",
                resp.getBody()
        );
    }

    @Test
    void whenNameValid_thenOkWithSuccessMessage() {
        String valid = "Master Bedroom";

        ResponseEntity<String> resp = controller.roomErrorCreate(valid);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals("Room added successfully!", resp.getBody());
    }

    @Test
    void whenNameValid_hasMaxLengthOf256_thenOkWithSuccessMessage() {
        String justLongEnough = "a".repeat(ValidationLimits.MAX_ROOM_LENGTH);

        ResponseEntity<String> resp = controller.roomErrorCreate(justLongEnough);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals("Room added successfully!", resp.getBody());
    }
}
