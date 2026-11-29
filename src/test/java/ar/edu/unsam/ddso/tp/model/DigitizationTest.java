package ar.edu.unsam.ddso.tp.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.unsam.ddso.tp.model.exceptions.TagAlreadyAssignedException;
import ar.edu.unsam.ddso.tp.model.exceptions.TagNotAssignedException;
import org.junit.jupiter.api.Test;

class DigitizationTest {

    private final Digitization digitization =
            new Digitization("https://archivo.example/tapa.jpg", "Tapa");

    @Test
    void addTagAssignsTheTag() {
        // Given
        Tag tag = new Tag(1L, "Prensa");

        // When
        digitization.addTag(tag);

        // Then
        assertTrue(digitization.hasTag(tag));
    }

    @Test
    void addingTheSameTagTwiceIsRejected() {
        // Given
        digitization.addTag(new Tag(1L, "Prensa"));

        // When / Then
        assertThrows(
                TagAlreadyAssignedException.class, () -> digitization.addTag(new Tag(1L, "Prensa")));
    }

    @Test
    void removeTagUnassignsTheTag() {
        // Given
        Tag tag = new Tag(1L, "Prensa");
        digitization.addTag(tag);

        // When
        digitization.removeTag(tag);

        // Then
        assertFalse(digitization.hasTag(tag));
    }

    @Test
    void removingATagThatIsNotAssignedIsRejected() {
        // When / Then
        assertThrows(
                TagNotAssignedException.class, () -> digitization.removeTag(new Tag(1L, "Prensa")));
    }
}
