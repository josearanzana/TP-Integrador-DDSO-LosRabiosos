package ar.edu.unsam.ddso.tp.dto;

import java.util.List;

public record DigitizationResponseDTO(
        Long id, Long pieceId, String url, String description, List<TagResponseDTO> tags) {}
