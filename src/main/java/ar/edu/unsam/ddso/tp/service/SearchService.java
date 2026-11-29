package ar.edu.unsam.ddso.tp.service;

import ar.edu.unsam.ddso.tp.dto.PageResponseDTO;
import ar.edu.unsam.ddso.tp.dto.PieceResponseDTO;
import ar.edu.unsam.ddso.tp.dto.PieceSearchRequestDTO;
import ar.edu.unsam.ddso.tp.model.Piece;
import ar.edu.unsam.ddso.tp.repository.PieceRepository;
import ar.edu.unsam.ddso.tp.repository.PieceSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Availability process: piece search. There will be many pieces, so filters run in the database
 * and results are always paginated.
 */
@Service
public class SearchService {

    static final int DEFAULT_PAGE_SIZE = 10;
    static final int MAX_PAGE_SIZE = 50;

    private final PieceRepository pieceRepository;

    public SearchService(PieceRepository pieceRepository) {
        this.pieceRepository = pieceRepository;
    }

    // ---------- Consultas ----------

    @Transactional(readOnly = true)
    public PageResponseDTO<PieceResponseDTO> searchPieces(PieceSearchRequestDTO request) {
        Page<Piece> result = pieceRepository.findAll(buildFilter(request), buildPage(request));
        return new PageResponseDTO<>(
                result.getContent().stream().map(DtoMapper::toPieceDto).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    // ---------- Privados ----------

    private Specification<Piece> buildFilter(PieceSearchRequestDTO request) {
        Specification<Piece> filter = PieceSpecifications.all();
        if (hasText(request.name())) {
            filter = filter.and(PieceSpecifications.nameContains(request.name()));
        }
        if (hasText(request.description())) {
            filter = filter.and(PieceSpecifications.descriptionContains(request.description()));
        }
        if (request.from() != null) {
            filter = filter.and(PieceSpecifications.createdFrom(request.from()));
        }
        if (request.to() != null) {
            filter = filter.and(PieceSpecifications.createdTo(request.to()));
        }
        if (hasText(request.tag())) {
            filter = filter.and(PieceSpecifications.hasTag(request.tag()));
        }
        return filter;
    }

    private Pageable buildPage(PieceSearchRequestDTO request) {
        int page = Math.max(request.page(), 0);
        int size = request.size() <= 0 ? DEFAULT_PAGE_SIZE : Math.min(request.size(), MAX_PAGE_SIZE);
        return PageRequest.of(page, size, Sort.by("id"));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
