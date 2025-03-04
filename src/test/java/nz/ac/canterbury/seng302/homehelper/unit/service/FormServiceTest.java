package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.FormResult;
import nz.ac.canterbury.seng302.homehelper.repository.FormRepository;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;

@Import(FormService.class)
public class FormServiceTest {

    List<FormResult> mockFormResultResponses = Arrays.asList(
            new FormResult("House", "What a lovely house!", Arrays.asList("Living Room", "Kitchen", "Bedroom")),
            new FormResult("Big Box", "It's completely empty", Collections.singletonList("One Big Room"))
    );

    @Test
    public void addFormResultTest() {
        // mock (spy) setup \/
        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(formRepositorySpy).save(Mockito.any(FormResult.class));

        // actual test code \/
        FormService formService = new FormService(formRepositorySpy);
        formService.addFormResult(new FormResult("Mansion", "It's completely empty", Collections.singletonList("One Big Room")));

        // get argument passed to formRepository.save() \/
        ArgumentCaptor<FormResult> formResultCaptor = ArgumentCaptor.forClass(FormResult.class);
        Mockito.verify(formRepositorySpy).save(formResultCaptor.capture());

        // validate argument passed is as expected \/
        FormResult capturedFormResult = formResultCaptor.getValue();
        Assertions.assertNotNull(capturedFormResult);
        Assertions.assertEquals("Mansion", capturedFormResult.getName());
        Assertions.assertEquals("It's completely empty", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(Collections.singletonList("One Big Room"), capturedFormResult.getRooms());


        // validate timestamp is set and is recent \/
        Assertions.assertNotNull(capturedFormResult.getCreatedTimestamp());
        Assertions.assertTrue(capturedFormResult.getCreatedTimestamp().isAfter(LocalDateTime.now().minusSeconds(1)));
        Assertions.assertTrue(capturedFormResult.getCreatedTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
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
//                formService.addFormResult(new FormResult(name, language))
//        );
//
//        Mockito.verify(formRepositorySpy, never()).findAll();
//    }
    @Test
    public void getFormResultsNoFilterCallsFindAll() {
        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
        Mockito.when(formRepositorySpy.findAll()).thenReturn(mockFormResultResponses);

        FormService formService = new FormService(formRepositorySpy);
        List<FormResult> formResults = formService.getFormResults("");

        Assertions.assertEquals(mockFormResultResponses, formResults);
        Mockito.verify(formRepositorySpy).findAll();
    }


    @Test
    public void getFormResultsNullFilterCallsFindAll() {
        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
        Mockito.when(formRepositorySpy.findAll()).thenReturn(mockFormResultResponses);

        FormService formService = new FormService(formRepositorySpy);
        List<FormResult> formResults = formService.getFormResults(null);

        Assertions.assertEquals(mockFormResultResponses, formResults);
        Mockito.verify(formRepositorySpy).findAll();
    }


    @Test
    public void getFormResultsNameFilterCallsFindByNameContainingIgnoreCase() {
        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
        Mockito.when(formRepositorySpy.findByNameContainingIgnoreCase(anyString()))
                .thenReturn(mockFormResultResponses);

        FormService formService = new FormService(formRepositorySpy);
        List<FormResult> formResults = formService.getFormResults("House");

        Assertions.assertEquals(mockFormResultResponses, formResults);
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
                .thenReturn(mockFormResultResponses);

        FormService formService = new FormService(formRepositorySpy);
        boolean uniqueness = formService.checkNameUniqueness("House");

        Assertions.assertFalse(uniqueness);
        Mockito.verify(formRepositorySpy).findByNameContainingIgnoreCase("House");
    }


//    @Test
//    public void getFormResultByValidIdTest() {
//        FormRepository formRepositorySpy = Mockito.mock(FormRepository.class);
//        FormResult expectedFormResult = new FormResult("House", "What a lovely house!", Arrays.asList("Living Room", "Kitchen", "Bedroom"));
//        Mockito.when(formRepositorySpy.findById(1L)).thenReturn(Optional.of(expectedFormResult));
//
//        FormService formService = new FormService(formRepositorySpy);
//        FormResult actualFormResult = formService.getFormResultById(1L);
//
//        Assertions.assertEquals(expectedFormResult, actualFormResult);
//        Mockito.verify(formRepositorySpy).findById(1L);
//    }
}
