//package nz.ac.canterbury.seng302.homehelper.unit.service;
//
//import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
//import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
//import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Mockito;
//import org.springframework.context.annotation.Import;
//
//import java.time.LocalDateTime;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.List;
//
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.never;
//
//@Import(RenovationRecordService.class)
//public class RenovationRecordServiceTest {
//
//    List<RenovationRecord> mockRenovationRecordRespons = Arrays.asList(
//            new RenovationRecord("House", "What a lovely house!", Arrays.asList("Living Room", "Kitchen", "Bedroom")),
//            new RenovationRecord("Big Box", "It's completely empty", Collections.singletonList("One Big Room"))
//    );
//
//    @Test
//    public void addFormResultTest() {
//        // mock (spy) setup \/
//        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
//        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(renovationRecordRepositorySpy).save(Mockito.any(RenovationRecord.class));
//
//        // actual test code \/
//        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy);
//        renovationRecordService.addFormResult(new RenovationRecord("Mansion", "It's completely empty", Collections.singletonList("One Big Room")));
//
//        // get argument passed to formRepository.save() \/
//        ArgumentCaptor<RenovationRecord> formResultCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
//        Mockito.verify(renovationRecordRepositorySpy).save(formResultCaptor.capture());
//
//        // validate argument passed is as expected \/
//        RenovationRecord capturedRenovationRecord = formResultCaptor.getValue();
//        Assertions.assertNotNull(capturedRenovationRecord);
//        Assertions.assertEquals("Mansion", capturedRenovationRecord.getName());
//        Assertions.assertEquals("It's completely empty", capturedRenovationRecord.getRenovationDescription());
//        Assertions.assertEquals(Collections.singletonList("One Big Room"), capturedRenovationRecord.getRooms());
//
//
//        // validate timestamp is set and is recent \/
//        Assertions.assertNotNull(capturedRenovationRecord.getCreatedTimestamp());
//        Assertions.assertTrue(capturedRenovationRecord.getCreatedTimestamp().isAfter(LocalDateTime.now().minusSeconds(1)));
//        Assertions.assertTrue(capturedRenovationRecord.getCreatedTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
//    }
//
//
////    static Stream<Arguments> invalidFormInputs() {
////        return Stream.of(
////                Arguments.of("", "Python"),   // Empty name
////                Arguments.of(" ", "Python"),  // Whitespace name
////                Arguments.of(null, "Python"), // Null name
////                Arguments.of("John", ""),     // Empty language
////                Arguments.of("John", " "),    // Whitespace language
////                Arguments.of("John", null)    // Null language
////        );
////    }
////    @ParameterizedTest
////    @MethodSource("invalidFormInputs")
////    public void addFormResultTest_invalidInputs(String name, String language) {
////        RenovationRecordRepository formRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
////        RenovationRecordService formService = new RenovationRecordService(formRepositorySpy);
////
////        Assertions.assertThrows(IllegalArgumentException.class, () ->
////                formService.addFormResult(new RenovationRecord(name, language))
////        );
////
////        Mockito.verify(formRepositorySpy, never()).findAll();
////    }
//    @Test
//    public void getFormResultsNoFilterCallsFindAll() {
//        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
//        Mockito.when(renovationRecordRepositorySpy.findAll()).thenReturn(mockRenovationRecordRespons);
//
//        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy);
//        List<RenovationRecord> renovationRecords = renovationRecordService.getFormResults("");
//
//        Assertions.assertEquals(mockRenovationRecordRespons, renovationRecords);
//        Mockito.verify(renovationRecordRepositorySpy).findAll();
//    }
//
//
//    @Test
//    public void getFormResultsNullFilterCallsFindAll() {
//        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
//        Mockito.when(renovationRecordRepositorySpy.findAll()).thenReturn(mockRenovationRecordRespons);
//
//        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy);
//        List<RenovationRecord> renovationRecords = renovationRecordService.getFormResults(null);
//
//        Assertions.assertEquals(mockRenovationRecordRespons, renovationRecords);
//        Mockito.verify(renovationRecordRepositorySpy).findAll();
//    }
//
//
//    @Test
//    public void getFormResultsNameFilterCallsFindByNameContainingIgnoreCase() {
//        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
//        Mockito.when(renovationRecordRepositorySpy.findByNameContainingIgnoreCase(anyString()))
//                .thenReturn(mockRenovationRecordRespons);
//
//        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy);
//        List<RenovationRecord> renovationRecords = renovationRecordService.getFormResults("House");
//
//        Assertions.assertEquals(mockRenovationRecordRespons, renovationRecords);
//        Mockito.verify(renovationRecordRepositorySpy, never()).findAll();
//        Mockito.verify(renovationRecordRepositorySpy).findByNameContainingIgnoreCase("House");
//    }
//
//    @Test
//    public void checkNameUniquenessWithNoMatchingNames() {
//        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
//        Mockito.when(renovationRecordRepositorySpy.findByNameContainingIgnoreCase("Mansion"))
//                .thenReturn(Collections.emptyList());
//
//        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy);
//        boolean uniqueness = renovationRecordService.checkNameUniqueness("Mansion");
//
//        Assertions.assertTrue(uniqueness);
//        Mockito.verify(renovationRecordRepositorySpy).findByNameContainingIgnoreCase("Mansion");
//    }
//
//    @Test
//    public void checkNameUniquenessWithMatchingNames() {
//        RenovationRecordRepository renovationRecordRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
//        Mockito.when(renovationRecordRepositorySpy.findByNameContainingIgnoreCase("House"))
//                .thenReturn(mockRenovationRecordRespons);
//
//        RenovationRecordService renovationRecordService = new RenovationRecordService(renovationRecordRepositorySpy);
//        boolean uniqueness = renovationRecordService.checkNameUniqueness("House");
//
//        Assertions.assertFalse(uniqueness);
//        Mockito.verify(renovationRecordRepositorySpy).findByNameContainingIgnoreCase("House");
//    }
//
//
////    @Test
////    public void getFormResultByValidIdTest() {
////        RenovationRecordRepository formRepositorySpy = Mockito.mock(RenovationRecordRepository.class);
////        RenovationRecord expectedFormResult = new RenovationRecord("House", "What a lovely house!", Arrays.asList("Living Room", "Kitchen", "Bedroom"));
////        Mockito.when(formRepositorySpy.findById(1L)).thenReturn(Optional.of(expectedFormResult));
////
////        RenovationRecordService formService = new RenovationRecordService(formRepositorySpy);
////        RenovationRecord actualFormResult = formService.getFormResultById(1L);
////
////        Assertions.assertEquals(expectedFormResult, actualFormResult);
////        Mockito.verify(formRepositorySpy).findById(1L);
////    }
//}
