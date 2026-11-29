package ar.edu.unsam.ddso.tp.controller;

import ar.edu.unsam.ddso.tp.dto.PageResponseDTO;
import ar.edu.unsam.ddso.tp.dto.PieceCreateRequestDTO;
import ar.edu.unsam.ddso.tp.dto.PieceResponseDTO;
import ar.edu.unsam.ddso.tp.dto.PieceSearchRequestDTO;
import ar.edu.unsam.ddso.tp.service.PieceService;
import ar.edu.unsam.ddso.tp.service.SearchService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pieces")
public class PieceController {

    private final PieceService pieceService;
    private final SearchService searchService;

    public PieceController(PieceService pieceService, SearchService searchService) {
        this.pieceService = pieceService;
        this.searchService = searchService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PieceResponseDTO create(@Valid @RequestBody PieceCreateRequestDTO request) {
        return pieceService.create(request);
    }

    @GetMapping("/{id}")
    public PieceResponseDTO getById(@PathVariable Long id) {
        return pieceService.getById(id);
    }

    /** Combined, paginated search. Without filters it lists every piece. */
    @GetMapping
    public PageResponseDTO<PieceResponseDTO> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate to,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return searchService.searchPieces(
                new PieceSearchRequestDTO(name, description, from, to, tag, page, size));
    }
}
