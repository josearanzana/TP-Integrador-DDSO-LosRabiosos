package ar.edu.unsam.ddso.tp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import ar.edu.unsam.ddso.tp.dto.PieceCreateRequestDTO;
import ar.edu.unsam.ddso.tp.dto.PieceResponseDTO;
import ar.edu.unsam.ddso.tp.exception.ResourceNotFoundException;
import ar.edu.unsam.ddso.tp.model.Digitization;
import ar.edu.unsam.ddso.tp.model.Piece;
import ar.edu.unsam.ddso.tp.repository.PieceRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PieceServiceTest {

    @Mock private PieceRepository pieceRepository;

    private PieceService service;

    @BeforeEach
    void setUp() {
        service = new PieceService(pieceRepository);
    }

    @Test
    void createSavesThePieceWithTodayAsCreationDate() {
        // Given
        when(pieceRepository.save(any(Piece.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        PieceResponseDTO result =
                service.create(new PieceCreateRequestDTO("  Diario Clarin ", "Edicion 1950"));

        // Then
        assertEquals("Diario Clarin", result.name());
        assertEquals(LocalDate.now(), result.creationDate());
    }

    @Test
    void getByIdIncludesTheDigitizationsOfThePiece() {
        // Given
        Piece piece = new Piece("Diario Clarin", "Edicion 1950");
        piece.setId(1L);
        piece.addDigitization(new Digitization("https://archivo.example/tapa.jpg", "Tapa"));
        when(pieceRepository.findById(1L)).thenReturn(Optional.of(piece));

        // When
        PieceResponseDTO result = service.getById(1L);

        // Then
        assertEquals(1, result.digitizations().size());
        assertEquals(1L, result.digitizations().get(0).pieceId());
    }

    @Test
    void getByIdFailsWhenThePieceDoesNotExist() {
        // Given
        when(pieceRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThrows(ResourceNotFoundException.class, () -> service.getById(99L));
    }
}
