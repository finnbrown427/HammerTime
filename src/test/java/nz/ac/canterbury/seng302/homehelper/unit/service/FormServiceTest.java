package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.FormRepository;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;

@Import(FormService.class)
public class FormServiceTest {

    List<RenovationRecord> mockRenovationRecordRespons = Arrays.asList(
            new RenovationRecord("House", "What a lovely house!", Arrays.asList("Living Room", "Kitchen", "Bedroom")),
            new RenovationRecord("Big Box", "It's completely empty", Collections.singletonList("One Big Room"))
    );

    @Test
    public void addFormResultTest() {
        // mock (spy) setup \/
        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(formRepositorySpy).save(Mockito.any(RenovationRecord.class));

        // actual test code \/
        FormService formService = new FormService(formRepositorySpy);
        formService.addFormResult(new RenovationRecord("Mansion", "It's completely empty", Collections.singletonList("One Big Room")));

        // get argument passed to formRepository.save() \/
        ArgumentCaptor<RenovationRecord> formResultCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(formRepositorySpy).save(formResultCaptor.capture());

        // validate argument passed is as expected \/
        RenovationRecord capturedRenovationRecord = formResultCaptor.getValue();
        Assertions.assertNotNull(capturedRenovationRecord);
        Assertions.assertEquals("Mansion", capturedRenovationRecord.getName());
        Assertions.assertEquals("It's completely empty", capturedRenovationRecord.getRenovationDescription());
        Assertions.assertEquals(Collections.singletonList("One Big Room"), capturedRenovationRecord.getRooms());


        // validate timestamp is set and is recent \/
        Assertions.assertNotNull(capturedRenovationRecord.getCreatedTimestamp());
        Assertions.assertTrue(capturedRenovationRecord.getCreatedTimestamp().isAfter(LocalDateTime.now().minusSeconds(1)));
        Assertions.assertTrue(capturedRenovationRecord.getCreatedTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
    }


//    static Stream<Arguments> invalidFormInputs() {
//        return Stream.of(
//                Arguments.of("", "Python"),   // Empty name
//                Arguments.of(" ", "Python"),  // Whitespace name
//                Arguments.of(null, "Python"), // Null name
//                Arguments.of("John", ""),     // Empty language
//                Arguments.of("John", " "),    // Whitespace language
//                Arguments.of("John", null)    // Null language
//        );
//    }
//    @ParameterizedTest
//    @MethodSource("invalidFormInputs")
//    public void addFormResultTest_invalidInputs(String name, String language) {
//        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
//        FormService formService = new FormService(formRepositorySpy);
//
//        Assertions.assertThrows(IllegalArgumentException.class, () ->
//                formService.addFormResult(new RenovationRecord(name, language))
//        );
//
//        Mockito.verify(formRepositorySpy, never()).findAll();
//    }
    @Test
    public void getFormResultsNoFilterCallsFindAll() {
        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
        Mockito.when(formRepositorySpy.findAll()).thenReturn(mockRenovationRecordRespons);

        FormService formService = new FormService(formRepositorySpy);
        List<RenovationRecord> renovationRecords = formService.getFormResults("");

        Assertions.assertEquals(mockRenovationRecordRespons, renovationRecords);
        Mockito.verify(formRepositorySpy).findAll();
    }


    @Test
    public void getFormResultsNullFilterCallsFindAll() {
        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
        Mockito.when(formRepositorySpy.findAll()).thenReturn(mockRenovationRecordRespons);

        FormService formService = new FormService(formRepositorySpy);
        List<RenovationRecord> renovationRecords = formService.getFormResults(null);

        Assertions.assertEquals(mockRenovationRecordRespons, renovationRecords);
        Mockito.verify(formRepositorySpy).findAll();
    }


    @Test
    public void getFormResultsNameFilterCallsFindByNameContainingIgnoreCase() {
        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
        Mockito.when(formRepositorySpy.findByNameContainingIgnoreCase(anyString()))
                .thenReturn(mockRenovationRecordRespons);

        FormService formService = new FormService(formRepositorySpy);
        List<RenovationRecord> renovationRecords = formService.getFormResults("House");

        Assertions.assertEquals(mockRenovationRecordRespons, renovationRecords);
        Mockito.verify(formRepositorySpy, never()).findAll();
        Mockito.verify(formRepositorySpy).findByNameContainingIgnoreCase("House");
    }

    @Test
    public void checkNameUniquenessWithNoMatchingNames() {
        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
        Mockito.when(formRepositorySpy.findByNameContainingIgnoreCase("Mansion"))
                .thenReturn(Collections.emptyList());

        FormService formService = new FormService(formRepositorySpy);
        boolean uniqueness = formService.checkNameUniqueness("Mansion");

        Assertions.assertTrue(uniqueness);
        Mockito.verify(formRepositorySpy).findByNameContainingIgnoreCase("Mansion");
    }

    @Test
    public void checkNameUniquenessWithMatchingNames() {
        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
        Mockito.when(formRepositorySpy.findByNameContainingIgnoreCase("House"))
                .thenReturn(mockRenovationRecordRespons);

        FormService formService = new FormService(formRepositorySpy);
        boolean uniqueness = formService.checkNameUniqueness("House");

        Assertions.assertFalse(uniqueness);
        Mockito.verify(formRepositorySpy).findByNameContainingIgnoreCase("House");
    }


//    @Test
//    public void getFormResultByValidIdTest() {
//        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
//        RenovationRecord expectedFormResult = new RenovationRecord("House", "What a lovely house!", Arrays.asList("Living Room", "Kitchen", "Bedroom"));
//        Mockito.when(formRepositorySpy.findById(1L)).thenReturn(Optional.of(expectedFormResult));
//
//        FormService formService = new FormService(formRepositorySpy);
//        RenovationRecord actualFormResult = formService.getFormResultById(1L);
//
//        Assertions.assertEquals(expectedFormResult, actualFormResult);
//        Mockito.verify(formRepositorySpy).findById(1L);
//    }
}
