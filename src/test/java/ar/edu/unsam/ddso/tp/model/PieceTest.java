package ar.edu.unsam.ddso.tp.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PieceTest {

    @Test
    void newPieceIsCreatedToday() {
        // Given / When
        Piece piece = new Piece("Diario", "Edicion 1950");

        // Then
        assertEquals(LocalDate.now(), piece.getCreationDate());
    }

    @Test
    void addDigitizationLinksBothSides() {
        // Given
        Piece piece = new Piece("Diario", "Edicion 1950");
        Digitization digitization = new Digitization("https://archivo.example/tapa.jpg", "Tapa");

        // When
        piece.addDigitization(digitization);

        // Then
        assertEquals(1, piece.getDigitizations().size());
        assertSame(piece, digitization.getPiece());
    }
}
