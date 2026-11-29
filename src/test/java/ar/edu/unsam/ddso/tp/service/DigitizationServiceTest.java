package ar.edu.unsam.ddso.tp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.unsam.ddso.tp.dto.DigitizationCreateRequestDTO;
import ar.edu.unsam.ddso.tp.dto.DigitizationResponseDTO;
import ar.edu.unsam.ddso.tp.exception.ResourceNotFoundException;
import ar.edu.unsam.ddso.tp.model.Digitization;
import ar.edu.unsam.ddso.tp.model.Piece;
import ar.edu.unsam.ddso.tp.model.Tag;
import ar.edu.unsam.ddso.tp.model.exceptions.TagAlreadyAssignedException;
import ar.edu.unsam.ddso.tp.repository.DigitizationRepository;
import ar.edu.unsam.ddso.tp.repository.PieceRepository;
import ar.edu.unsam.ddso.tp.repository.TagRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DigitizationServiceTest {

    @Mock private DigitizationRepository digitizationRepository;
    @Mock private PieceRepository pieceRepository;
    @Mock private TagRepository tagRepository;

    private DigitizationService service;
    private Piece piece;

    @BeforeEach
    void setUp() {
        service = new DigitizationService(digitizationRepository, pieceRepository, tagRepository);
        piece = new Piece("Diario Clarin", "Edicion 1950");
        piece.setId(1L);
    }

    @Test
    void createAddsTheDigitizationToThePiece() {
        // Given
        when(pieceRepository.findById(1L)).thenReturn(Optional.of(piece));
        when(digitizationRepository.save(any(Digitization.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        DigitizationResponseDTO result =
                service.create(
                        1L,
                        new DigitizationCreateRequestDTO("https://archivo.example/tapa.jpg", "Tapa"));

        // Then
        assertEquals(1L, result.pieceId());
        assertEquals(1, piece.getDigitizations().size());
    }

    @Test
    void createFailsWhenThePieceDoesNotExist() {
        // Given
        when(pieceRepository.findById(99L)).thenReturn(Optional.empty());
        DigitizationCreateRequestDTO request = new DigitizationCreateRequestDTO("https://x", "y");

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> service.create(99L, request));
        verify(digitizationRepository, never()).save(any());
    }

    @Test
    void addTagAssignsAnExistingTag() {
        // Given
        Digitization digitization = digitizationOfPiece();
        when(digitizationRepository.findById(10L)).thenReturn(Optional.of(digitization));
        when(tagRepository.findById(2L)).thenReturn(Optional.of(new Tag(2L, "Prensa")));
        when(digitizationRepository.save(digitization)).thenReturn(digitization);

        // When
        DigitizationResponseDTO result = service.addTag(10L, 2L);

        // Then
        assertEquals(1, result.tags().size());
        assertEquals("Prensa", result.tags().get(0).name());
    }

    @Test
    void addTagFailsWhenTheTagIsAlreadyAssigned() {
        // Given
        Digitization digitization = digitizationOfPiece();
        digitization.addTag(new Tag(2L, "Prensa"));
        when(digitizationRepository.findById(10L)).thenReturn(Optional.of(digitization));
        when(tagRepository.findById(2L)).thenReturn(Optional.of(new Tag(2L, "Prensa")));

        // When / Then
        assertThrows(TagAlreadyAssignedException.class, () -> service.addTag(10L, 2L));
        verify(digitizationRepository, never()).save(any());
    }

    @Test
    void addTagFailsWhenTheTagDoesNotExist() {
        // Given
        when(digitizationRepository.findById(10L)).thenReturn(Optional.of(digitizationOfPiece()));
        when(tagRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> service.addTag(10L, 99L));
    }

    private Digitization digitizationOfPiece() {
        Digitization digitization = new Digitization("https://archivo.example/tapa.jpg", "Tapa");
        digitization.setId(10L);
        piece.addDigitization(digitization);
        return digitization;
    }
}
