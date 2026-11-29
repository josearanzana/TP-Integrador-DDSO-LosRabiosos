package ar.edu.unsam.ddso.tp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.unsam.ddso.tp.dto.TagRequestDTO;
import ar.edu.unsam.ddso.tp.dto.TagResponseDTO;
import ar.edu.unsam.ddso.tp.exception.ResourceNotFoundException;
import ar.edu.unsam.ddso.tp.model.Tag;
import ar.edu.unsam.ddso.tp.model.exceptions.DuplicateTagNameException;
import ar.edu.unsam.ddso.tp.model.exceptions.TagInUseException;
import ar.edu.unsam.ddso.tp.repository.DigitizationRepository;
import ar.edu.unsam.ddso.tp.repository.TagRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TagServiceTest {

    @Mock private TagRepository tagRepository;
    @Mock private DigitizationRepository digitizationRepository;

    private TagService service;

    @BeforeEach
    void setUp() {
        service = new TagService(tagRepository, digitizationRepository);
    }

    @Test
    void createSavesTheTrimmedName() {
        // Given
        when(tagRepository.existsByNameIgnoreCase("Historia")).thenReturn(false);
        when(tagRepository.save(any(Tag.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        TagResponseDTO result = service.create(new TagRequestDTO("  Historia "));

        // Then
        assertEquals("Historia", result.name());
    }

    @Test
    void createRejectsADuplicateName() {
        // Given
        when(tagRepository.existsByNameIgnoreCase("historia")).thenReturn(true);

        // When / Then
        assertThrows(
                DuplicateTagNameException.class, () -> service.create(new TagRequestDTO("historia")));
        verify(tagRepository, never()).save(any());
    }

    @Test
    void renameChangesTheName() {
        // Given
        Tag tag = new Tag(1L, "Prensa");
        when(tagRepository.findById(1L)).thenReturn(Optional.of(tag));
        when(tagRepository.existsByNameIgnoreCaseAndIdNot("Prensa grafica", 1L)).thenReturn(false);
        when(tagRepository.save(tag)).thenReturn(tag);

        // When
        TagResponseDTO result = service.rename(1L, new TagRequestDTO("Prensa grafica"));

        // Then
        assertEquals("Prensa grafica", result.name());
    }

    @Test
    void renameRejectsANameUsedByAnotherTag() {
        // Given
        when(tagRepository.findById(1L)).thenReturn(Optional.of(new Tag(1L, "Prensa")));
        when(tagRepository.existsByNameIgnoreCaseAndIdNot("Historia", 1L)).thenReturn(true);

        // When / Then
        assertThrows(
                DuplicateTagNameException.class,
                () -> service.rename(1L, new TagRequestDTO("Historia")));
    }

    @Test
    void deleteRemovesAnUnusedTag() {
        // Given
        Tag tag = new Tag(1L, "Prensa");
        when(tagRepository.findById(1L)).thenReturn(Optional.of(tag));
        when(digitizationRepository.existsByTagsId(1L)).thenReturn(false);

        // When
        service.delete(1L);

        // Then
        verify(tagRepository).delete(tag);
    }

    @Test
    void deleteRejectsATagInUse() {
        // Given
        when(tagRepository.findById(1L)).thenReturn(Optional.of(new Tag(1L, "Prensa")));
        when(digitizationRepository.existsByTagsId(1L)).thenReturn(true);

        // When / Then
        assertThrows(TagInUseException.class, () -> service.delete(1L));
        verify(tagRepository, never()).delete(any());
    }

    @Test
    void deleteFailsWhenTheTagDoesNotExist() {
        // Given
        when(tagRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> service.delete(99L));
    }
}
