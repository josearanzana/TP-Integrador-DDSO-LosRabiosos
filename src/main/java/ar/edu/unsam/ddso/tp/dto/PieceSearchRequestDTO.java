package ar.edu.unsam.ddso.tp.dto;

import java.time.LocalDate;

/** Search filters. Every filter is optional and they are combined with AND. */
public record PieceSearchRequestDTO(
        String name,
        String description,
        LocalDate from,
        LocalDate to,
        String tag,
        int page,
        int size) {}
