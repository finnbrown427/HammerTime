//package nz.ac.canterbury.seng302.homehelper.unit.service;
//
//import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
//import nz.ac.canterbury.seng302.homehelper.entity.Account;
//import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
//import nz.ac.canterbury.seng302.homehelper.entity.Room;
//import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
//import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
//import nz.ac.canterbury.seng302.homehelper.service.AccountService;
//import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
//import nz.ac.canterbury.seng302.homehelper.service.RoomService;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Mockito;
//import org.springframework.context.annotation.Import;
//import org.springframework.ui.Model;
//
//import java.time.LocalDateTime;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.List;
//import java.util.Optional;
//
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.never;
//import static org.mockito.Mockito.when;
//
//@Import(RenovationRecordService.class)
//
//
//public class RenovationRecordServiceTest {
//
//    private static RenovationFormController renovationFormController;
//    private static RenovationRecordService renovationRecordServiceSpy;
//    private static AccountService accountServiceSpy;
//    private static RoomService roomService;
//
//    private static final long accountId = 1L;
//
//    private Account mockAccount;
//
//    private final RenovationRecordRepository renovationRecordRepositorySpy;
//
//    @BeforeAll
//    static void initMockControllers() {
//        renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        accountServiceSpy = Mockito.mock(AccountService.class);
//        roomService = Mockito.mock(RoomService.class);
//        renovationFormController = new RenovationFormController(renovationRecordServiceSpy, accountServiceSpy, roomService);
//
//        renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
//
//    }
//
//    @BeforeEach
//    void setup() {
//        // Mock account to associate fake account with record
//        mockAccount = Mockito.mock(Account.class);
//        when(mockAccount.getId()).thenReturn(accountId);
//        when(accountServiceSpy.getCurrentUserAccount()).thenReturn("test@example.com");
//        when(accountServiceSpy.getAccount("test@example.com")).thenReturn(mockAccount);
//    }
//
////    List<RenovationRecord> mockRenovationRecordRespons = Arrays.asList(
////            new RenovationRecord("House", "What a lovely house!", Arrays.asList("Living Room", "Kitchen", "Bedroom")),
////            new RenovationRecord("Big Box", "It's completely empty", Collections.singletonList("One Big Room"))
////    );
//
////    @Test
////    public void addFormResultTest() {
////        // mock (spy) setup \/
////        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
////        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(renovationRecordRepositorySpy).save(Mockito.any(RenovationRecord.class));
////
////        // actual test code \/
////        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy);
////        renovationRecordService.addRenovationRecord(new RenovationRecord("Mansion", "It's completely empty", Collections.singletonList("One Big Room")));
////
////        // get argument passed to formRepository.save() \/
////        ArgumentCaptor<RenovationRecord> formResultCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
////        Mockito.verify(renovationRecordRepositorySpy).save(formResultCaptor.capture());
////
////        // validate argument passed is as expected \/
////        RenovationRecord capturedRenovationRecord = formResultCaptor.getValue();
////        Assertions.assertNotNull(capturedRenovationRecord);
////        Assertions.assertEquals("Mansion", capturedRenovationRecord.getName());
////        Assertions.assertEquals("It's completely empty", capturedRenovationRecord.getRenovationDescription());
////        Assertions.assertEquals(Collections.singletonList("One Big Room"), capturedRenovationRecord.getRooms());
////
////
////        // validate timestamp is set and is recent \/
////        Assertions.assertNotNull(capturedRenovationRecord.getCreatedTimestamp());
////        Assertions.assertTrue(capturedRenovationRecord.getCreatedTimestamp().isAfter(LocalDateTime.now().minusSeconds(1)));
////        Assertions.assertTrue(capturedRenovationRecord.getCreatedTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
////    }
////
////
//////    static Stream<Arguments> invalidFormInputs() {
//////        return Stream.of(
//////                Arguments.of("", "Python"),   // Empty name
//////                Arguments.of(" ", "Python"),  // Whitespace name
//////                Arguments.of(null, "Python"), // Null name
//////                Arguments.of("John", ""),     // Empty language
//////                Arguments.of("John", " "),    // Whitespace language
//////                Arguments.of("John", null)    // Null language
//////        );
//////    }
//////    @ParameterizedTest
//////    @MethodSource("invalidFormInputs")
//////    public void addFormResultTest_invalidInputs(String name, String language) {
//////        RenovationRecordRepository formRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
//////        RenovationRecordService formService = new RenovationRecordService(formRepositorySpy);
//////
//////        Assertions.assertThrows(IllegalArgumentException.class, () ->
//////                formService.addFormResult(new RenovationRecord(name, language))
//////        );
//////
//////        Mockito.verify(formRepositorySpy, never()).findAll();
//////    }
////    @Test
////    public void getFormResultsNoFilterCallsFindAll() {
////        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
////        Mockito.when(renovationRecordRepositorySpy.findAll()).thenReturn(mockRenovationRecordRespons);
////
////        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy);
////        List<RenovationRecord> renovationRecords = renovationRecordService.getRenovationRecord(null);
////
////        Assertions.assertEquals(mockRenovationRecordRespons, renovationRecords);
////        Mockito.verify(renovationRecordRepositorySpy).findAll();
////    }
////
////
////    @Test
////    public void getFormResultsNullFilterCallsFindAll() {
////        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
////        Mockito.when(renovationRecordRepositorySpy.findAll()).thenReturn(mockRenovationRecordRespons);
////
////        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy);
////        List<RenovationRecord> renovationRecords = renovationRecordService.getFormResults(null);
////
////        Assertions.assertEquals(mockRenovationRecordRespons, renovationRecords);
////        Mockito.verify(renovationRecordRepositorySpy).findAll();
////    }
////
////
////    @Test
////    public void getFormResultsNameFilterCallsFindByNameContainingIgnoreCase() {
////        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
////        Mockito.when(renovationRecordRepositorySpy.findByNameContainingIgnoreCase(anyString()))
////                .thenReturn(mockRenovationRecordRespons);
////
////        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy);
////        List<RenovationRecord> renovationRecords = renovationRecordService.getFormResults("House");
////
////        Assertions.assertEquals(mockRenovationRecordRespons, renovationRecords);
////        Mockito.verify(renovationRecordRepositorySpy, never()).findAll();
////        Mockito.verify(renovationRecordRepositorySpy).findByNameContainingIgnoreCase("House");
////    }
////
//@Test
//public void testNonUniqueNameDifferentId_ReturnsTrue() {
//    RenovationRecord existingRecord = new RenovationRecord("House", "Old description", 1L, mockAccount);
//    List<RenovationRecord> existingRecords = Arrays.asList(existingRecord);
//
//    Mockito.when(renovationRecordRepositorySpy.findByAccount(1L))
//            .thenReturn(existingRecords);
//
//    RenovationRecord newRecord = new RenovationRecord("House", "Newly built!", 2L, mockAccount);
//    boolean result = renovationRecordService.checkRecordNameUniquenessWithinUser(1L, newRecord);
//
//    Assertions.assertTrue(result);
//    Mockito.verify(renovationRecordRepositorySpy).findByAccount(1L);
//}
//
//
//@Test
//public void checkNameUniquenessWithUniqueName() {
//    RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
//    Account mockAccount = Mockito.mock(Account.class);
//    when(mockAccount.getId()).thenReturn(1L);
//
//    // Mock response with a single renovation record for the user
//    List<RenovationRecord> mockRenovationRecordResponse = Arrays.asList(
//            new RenovationRecord("House", "What a lovely house!", null, mockAccount)
//    );
//
//    // When repository is called, return the list with one renovation record
//    Mockito.when(renovationRecordRepositorySpy.findByAccount(1L))
//            .thenReturn(mockRenovationRecordResponse);
//
//    RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy, Mockito.mock(RoomRepository.class));
//    RenovationRecord renovationRecord = new RenovationRecord("New House", "A newly built house.", null, mockAccount);
//
//    boolean uniqueness = renovationRecordService.checkRecordNameUniquenessWithinUser(1L, renovationRecord);
//
//    // Assert that the name is unique
//    Assertions.assertFalse(uniqueness);
//    Mockito.verify(renovationRecordRepositorySpy).findByAccount(1L);
//}
//
//
//
//    @Test
//    public void getRenovationRecordbyIDTest() {
//        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
//        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
//
//        RenovationRecord renovationRecord = new RenovationRecord("House", "What a lovely house!", null, mockAccount);
//        Long renoID = 1L; // Set a valid ID
//        renovationRecord.setId(renoID); // Manually set the ID
//
//        Room room1 = new Room(renovationRecord);
//        room1.setName("Living Room");
//        Room room2 = new Room(renovationRecord);
//        room2.setName("Bedroom");
//        Room room3 = new Room(renovationRecord);
//        room3.setName("Kitchen");
//
//        List<Room> mockRooms = Arrays.asList(room1, room2, room3);
//
//        Mockito.when(renovationRecordRepositorySpy.findById(renoID))
//                .thenReturn(Optional.of(renovationRecord));
//
//        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy, roomRepositorySpy);
//        RenovationRecord actualRenovationResult = renovationRecordService.getRenovationRecordById(renoID);
//
//        Assertions.assertEquals(renovationRecord, actualRenovationResult);
//        Mockito.verify(renovationRecordRepositorySpy).findById(renoID);
//    }
//}
