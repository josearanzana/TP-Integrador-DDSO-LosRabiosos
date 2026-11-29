package ar.edu.unsam.ddso.tp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DigitizationCreateRequestDTO(
        @NotBlank @Size(max = 2048) String url, @Size(max = 2000) String description) {}
