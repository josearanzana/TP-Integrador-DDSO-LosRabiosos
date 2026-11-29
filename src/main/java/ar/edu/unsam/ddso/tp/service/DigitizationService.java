package ar.edu.unsam.ddso.tp.service;

import ar.edu.unsam.ddso.tp.dto.DigitizationCreateRequestDTO;
import ar.edu.unsam.ddso.tp.dto.DigitizationResponseDTO;
import ar.edu.unsam.ddso.tp.exception.ResourceNotFoundException;
import ar.edu.unsam.ddso.tp.model.Digitization;
import ar.edu.unsam.ddso.tp.model.Piece;
import ar.edu.unsam.ddso.tp.model.Tag;
import ar.edu.unsam.ddso.tp.repository.DigitizationRepository;
import ar.edu.unsam.ddso.tp.repository.PieceRepository;
import ar.edu.unsam.ddso.tp.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Digitization process (associating resources to a piece) and cataloguing (tags). */
@Service
public class DigitizationService {

    private final DigitizationRepository digitizationRepository;
    private final PieceRepository pieceRepository;
    private final TagRepository tagRepository;

    public DigitizationService(
            DigitizationRepository digitizationRepository,
            PieceRepository pieceRepository,
            TagRepository tagRepository) {
        this.digitizationRepository = digitizationRepository;
        this.pieceRepository = pieceRepository;
        this.tagRepository = tagRepository;
    }

    // ---------- Operaciones ----------

    @Transactional
    public DigitizationResponseDTO create(Long pieceId, DigitizationCreateRequestDTO request) {
        Piece piece =
                pieceRepository
                        .findById(pieceId)
                        .orElseThrow(() -> new ResourceNotFoundException("Piece", pieceId));
        Digitization digitization = new Digitization(request.url().trim(), request.description());
        piece.addDigitization(digitization);
        return DtoMapper.toDigitizationDto(digitizationRepository.save(digitization));
    }

    @Transactional
    public DigitizationResponseDTO addTag(Long digitizationId, Long tagId) {
        Digitization digitization = findDigitization(digitizationId);
        digitization.addTag(findTag(tagId));
        return DtoMapper.toDigitizationDto(digitizationRepository.save(digitization));
    }

    @Transactional
    public DigitizationResponseDTO removeTag(Long digitizationId, Long tagId) {
        Digitization digitization = findDigitization(digitizationId);
        digitization.removeTag(findTag(tagId));
        return DtoMapper.toDigitizationDto(digitizationRepository.save(digitization));
    }

    // ---------- Privados ----------

    private Digitization findDigitization(Long id) {
        return digitizationRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Digitization", id));
    }

    private Tag findTag(Long id) {
        return tagRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", id));
    }
}
