package ar.edu.unsam.ddso.tp.service;

import ar.edu.unsam.ddso.tp.dto.TagRequestDTO;
import ar.edu.unsam.ddso.tp.dto.TagResponseDTO;
import ar.edu.unsam.ddso.tp.exception.ResourceNotFoundException;
import ar.edu.unsam.ddso.tp.model.Tag;
import ar.edu.unsam.ddso.tp.model.exceptions.DuplicateTagNameException;
import ar.edu.unsam.ddso.tp.model.exceptions.TagInUseException;
import ar.edu.unsam.ddso.tp.repository.DigitizationRepository;
import ar.edu.unsam.ddso.tp.repository.TagRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cataloguing: the closed set of tags, which an administrator can change at runtime. */
@Service
public class TagService {

    private final TagRepository tagRepository;
    private final DigitizationRepository digitizationRepository;

    public TagService(TagRepository tagRepository, DigitizationRepository digitizationRepository) {
        this.tagRepository = tagRepository;
        this.digitizationRepository = digitizationRepository;
    }

    // ---------- Consultas ----------

    @Transactional(readOnly = true)
    public List<TagResponseDTO> findAll() {
        return tagRepository.findAllByOrderByNameAsc().stream().map(DtoMapper::toTagDto).toList();
    }

    // ---------- Operaciones ----------

    @Transactional
    public TagResponseDTO create(TagRequestDTO request) {
        String name = request.name().trim();
        if (tagRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateTagNameException(name);
        }
        return DtoMapper.toTagDto(tagRepository.save(new Tag(name)));
    }

    @Transactional
    public TagResponseDTO rename(Long id, TagRequestDTO request) {
        Tag tag = findTag(id);
        String name = request.name().trim();
        if (tagRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateTagNameException(name);
        }
        tag.setName(name);
        return DtoMapper.toTagDto(tagRepository.save(tag));
    }

    @Transactional
    public void delete(Long id) {
        Tag tag = findTag(id);
        if (digitizationRepository.existsByTagsId(id)) {
            throw new TagInUseException(tag.getName());
        }
        tagRepository.delete(tag);
    }

    // ---------- Privados ----------

    private Tag findTag(Long id) {
        return tagRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", id));
    }
}
