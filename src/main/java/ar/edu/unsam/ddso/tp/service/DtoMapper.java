package ar.edu.unsam.ddso.tp.service;

import ar.edu.unsam.ddso.tp.dto.DigitizationResponseDTO;
import ar.edu.unsam.ddso.tp.dto.PieceResponseDTO;
import ar.edu.unsam.ddso.tp.dto.TagResponseDTO;
import ar.edu.unsam.ddso.tp.model.Digitization;
import ar.edu.unsam.ddso.tp.model.Piece;
import ar.edu.unsam.ddso.tp.model.Tag;
import java.util.Comparator;

/** Entity to DTO mapping shared by the services. Entities never leave the service layer. */
final class DtoMapper {

    private DtoMapper() {}

    static TagResponseDTO toTagDto(Tag tag) {
        return new TagResponseDTO(tag.getId(), tag.getName());
    }

    static DigitizationResponseDTO toDigitizationDto(Digitization digitization) {
        return new DigitizationResponseDTO(
                digitization.getId(),
                digitization.getPiece().getId(),
                digitization.getUrl(),
                digitization.getDescription(),
                digitization.getTags().stream()
                        .map(DtoMapper::toTagDto)
                        .sorted(Comparator.comparing(TagResponseDTO::name))
                        .toList());
    }

    static PieceResponseDTO toPieceDto(Piece piece) {
        return new PieceResponseDTO(
                piece.getId(),
                piece.getName(),
                piece.getDescription(),
                piece.getCreationDate(),
                piece.getDigitizations().stream().map(DtoMapper::toDigitizationDto).toList());
    }
}
