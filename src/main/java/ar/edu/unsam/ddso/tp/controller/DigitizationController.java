package ar.edu.unsam.ddso.tp.controller;

import ar.edu.unsam.ddso.tp.dto.DigitizationCreateRequestDTO;
import ar.edu.unsam.ddso.tp.dto.DigitizationResponseDTO;
import ar.edu.unsam.ddso.tp.service.DigitizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DigitizationController {

    private final DigitizationService digitizationService;

    public DigitizationController(DigitizationService digitizationService) {
        this.digitizationService = digitizationService;
    }

    @PostMapping("/pieces/{pieceId}/digitizations")
    @ResponseStatus(HttpStatus.CREATED)
    public DigitizationResponseDTO create(
            @PathVariable Long pieceId, @Valid @RequestBody DigitizationCreateRequestDTO request) {
        return digitizationService.create(pieceId, request);
    }

    @PostMapping("/digitizations/{digitizationId}/tags/{tagId}")
    public DigitizationResponseDTO addTag(@PathVariable Long digitizationId, @PathVariable Long tagId) {
        return digitizationService.addTag(digitizationId, tagId);
    }

    @DeleteMapping("/digitizations/{digitizationId}/tags/{tagId}")
    public DigitizationResponseDTO removeTag(
            @PathVariable Long digitizationId, @PathVariable Long tagId) {
        return digitizationService.removeTag(digitizationId, tagId);
    }
}
