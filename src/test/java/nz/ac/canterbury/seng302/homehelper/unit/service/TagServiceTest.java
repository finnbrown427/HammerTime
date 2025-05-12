package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TagServiceTest {

    private static TagService tagService;
    private static TagRepository tagRepositorySpy;

    @BeforeAll
    static void initMocks() {
        tagRepositorySpy = Mockito.mock(TagRepository.class);
        tagService = new TagService(tagRepositorySpy);
    }

    @BeforeEach
    void resetMocks() {
        Mockito.reset(tagRepositorySpy);
    }

    @Test
    public void checkTagIsOwned_TagNotPresent_NoDeletion() {
        when(tagRepositorySpy.findById(1L)).thenReturn(Optional.empty());

        tagService.checkTagIsOwned(1);

        verify(tagRepositorySpy, never()).delete(any(Tag.class));
    }

    @Test
    public void checkTagIsOwned_TagPresentNoRecords_DeletesTag() {
        Tag tag = new Tag("OrphanTag");
        tag.setId(1L);
        when(tagRepositorySpy.findById(1L)).thenReturn(Optional.of(tag));

        tagService.checkTagIsOwned(1);

        verify(tagRepositorySpy, times(1)).delete(tag);
    }

    @Test
    public void checkTagIsOwned_TagPresentWithRecords_NoDeletion() {
        Tag tag = new Tag("InUseTag");
        tag.setId(2L);

        Account account = Mockito.mock(Account.class);
        RenovationRecord renovationRecord = new RenovationRecord("test","description go here", List.of(), account, null);
        tag.addRenovationRecord(renovationRecord);
        when(tagRepositorySpy.findById(2L)).thenReturn(Optional.of(tag));

        tagService.checkTagIsOwned(2);


        verify(tagRepositorySpy, never()).delete(any(Tag.class));
    }

    @Test
    public void getTag_TagDoesNotExist_ReturnNewTag(){
        String tagName = "newTag";
        when(tagRepositorySpy.findByTagName(tagName)).thenReturn(null);
        when(tagRepositorySpy.save(any(Tag.class))).thenReturn(new Tag(tagName));

        Tag tag = tagService.getTag(tagName);

        assertNotNull(tag);
        verify(tagRepositorySpy, times(1)).save(any(Tag.class));

    }

    @Test
    public void getTag_TagExists_ReturnExistingTag(){
        String tagName = "newTag";
        when(tagRepositorySpy.findByTagName(tagName)).thenReturn(new Tag(tagName));
        when(tagRepositorySpy.save(any(Tag.class))).thenReturn(new Tag(tagName));

        Tag tag = tagService.getTag(tagName);

        assertNotNull(tag);
        verify(tagRepositorySpy, never()).save(any(Tag.class));

    }
}