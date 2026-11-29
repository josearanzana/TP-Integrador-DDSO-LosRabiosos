package ar.edu.unsam.ddso.tp.service;

import ar.edu.unsam.ddso.tp.dto.PieceCreateRequestDTO;
import ar.edu.unsam.ddso.tp.dto.PieceResponseDTO;
import ar.edu.unsam.ddso.tp.exception.ResourceNotFoundException;
import ar.edu.unsam.ddso.tp.model.Piece;
import ar.edu.unsam.ddso.tp.repository.PieceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Digitization process: registration of physical pieces. */
@Service
public class PieceService {

    private final PieceRepository pieceRepository;

    public PieceService(PieceRepository pieceRepository) {
        this.pieceRepository = pieceRepository;
    }

    // ---------- Consultas ----------

    @Transactional(readOnly = true)
    public PieceResponseDTO getById(Long id) {
        return DtoMapper.toPieceDto(findPiece(id));
    }

    // ---------- Operaciones ----------

    @Transactional
    public PieceResponseDTO create(PieceCreateRequestDTO request) {
        Piece piece = new Piece(request.name().trim(), request.description());
        return DtoMapper.toPieceDto(pieceRepository.save(piece));
    }

    // ---------- Privados ----------

    private Piece findPiece(Long id) {
        return pieceRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Piece", id));
    }
}
